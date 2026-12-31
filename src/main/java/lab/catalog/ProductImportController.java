package lab.catalog;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductImportController {

    /** Heap threshold used by the sample import check. */
    private static final long MAX_HEAP_MB_FOR_SAMPLE = 256;

    private final ProductImportService importService;

    public ProductImportController(ProductImportService importService) {
        this.importService = importService;
    }

    /**
     * Upload a product catalog CSV:
     * curl -F file=@products.csv localhost:8080/api/products/import
     */
    @PostMapping("/import")
    public ResponseEntity<Map<String, Object>> importProducts(
            @RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "file is empty"));
        }
        int imported = importService.importProducts(file.getInputStream());
        return ResponseEntity.ok(Map.of(
                "fileName", file.getOriginalFilename(),
                "fileSizeBytes", file.getSize(),
                "imported", imported));
    }

    /** Imports the small sample catalog bundled with the app. */
    @GetMapping("/import/sample/small")
    public Map<String, Object> importSmallSample() throws IOException {
        long heapBefore = usedHeapBytes();
        int imported;
        try (InputStream input = getClass().getResourceAsStream("/catalog/small-catalog.csv")) {
            imported = importService.importProducts(input);
        }
        return Map.of(
                "file", "catalog/small-catalog.csv (bundled)",
                "imported", imported,
                "heapUsedBeforeMb", heapBefore / (1024 * 1024),
                "heapUsedAfterMb", usedHeapBytes() / (1024 * 1024));
    }

    /**
     * Imports a large sample catalog. The file is generated next to the small
     * sample file on first use, then imported through the same code as an
     * upload. Checks the heap limit first; pass force=true to run regardless.
     */
    @GetMapping("/import/sample/large")
    public Map<String, Object> importLargeSample(
            @RequestParam(name = "rows", defaultValue = "2000000") int rows,
            @RequestParam(name = "force", defaultValue = "false") boolean force) throws IOException {
        long maxHeapMb = Runtime.getRuntime().maxMemory() / (1024 * 1024);
        boolean memoryLimitSet = maxHeapMb <= MAX_HEAP_MB_FOR_SAMPLE;

        Path largeFile = catalogFolder().resolve("large-catalog-" + rows + ".csv");
        if (!Files.exists(largeFile)) {
            generateLargeCatalogFile(largeFile, rows);
        }

        if (!memoryLimitSet && !force) {
            return Map.of(
                    "file", largeFile.toAbsolutePath().toString(),
                    "fileSizeMb", Files.size(largeFile) / (1024 * 1024),
                    "memoryLimitSet", false,
                    "maxHeapMb", maxHeapMb,
                    "imported", 0,
                    "message", "Heap limit is not set (max heap is " + maxHeapMb
                            + " MB). "
                            + "Restart the app with VM argument -Xmx128m, "
                            + "or add ?force=true to import anyway.");
        }

        long heapBefore = usedHeapBytes();
        int imported;
        try (InputStream input = Files.newInputStream(largeFile)) {
            imported = importService.importProducts(input);
        }
        return Map.of(
                "file", largeFile.toAbsolutePath().toString(),
                "fileSizeMb", Files.size(largeFile) / (1024 * 1024),
                "memoryLimitSet", memoryLimitSet,
                "maxHeapMb", maxHeapMb,
                "imported", imported,
                "heapUsedBeforeMb", heapBefore / (1024 * 1024),
                "heapUsedAfterMb", usedHeapBytes() / (1024 * 1024));
    }

    /**
     * The folder holding the sample catalog files: src/main/resources/catalog/
     * when running from the project directory (as in Eclipse), otherwise the
     * built copy under target/classes/catalog/, otherwise the temp directory.
     */
    private Path catalogFolder() throws IOException {
        Path sourceFolder = Path.of("src/main/resources/catalog");
        if (Files.isDirectory(sourceFolder)) {
            return sourceFolder;
        }
        Path builtFolder = Path.of("target/classes/catalog");
        if (Files.isDirectory(Path.of("target/classes"))) {
            Files.createDirectories(builtFolder);
            return builtFolder;
        }
        return Path.of(System.getProperty("java.io.tmpdir"));
    }

    /** Writes the large sample catalog row by row, using constant memory. */
    private void generateLargeCatalogFile(Path file, int rows) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write("sku,name,price\n");
            for (int i = 1; i <= rows; i++) {
                writer.write("SKU-" + i + ",Product " + i + ",19.99\n");
            }
        }
    }

    /** Generates a catalog of the given size and imports it, reporting heap usage. */
    @GetMapping("/import/demo")
    public Map<String, Object> demo(@RequestParam(name = "rows", defaultValue = "1000000") int rows) throws IOException {
        long heapBefore = usedHeapBytes();
        int imported = importService.importProducts(new GeneratedCatalogStream(rows));
        long heapAfter = usedHeapBytes();

        return Map.of(
                "rows", rows,
                "imported", imported,
                "approxFileSizeMb", rows * 26 / (1024 * 1024),
                "heapUsedBeforeMb", heapBefore / (1024 * 1024),
                "heapUsedAfterMb", heapAfter / (1024 * 1024));
    }

    private long usedHeapBytes() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.totalMemory() - runtime.freeMemory();
    }

    /** Generates catalog CSV rows on the fly. */
    private static class GeneratedCatalogStream extends InputStream {
        private final int totalRows;
        private int nextRow = 1;
        private byte[] buffer = "sku,name,price\n".getBytes(StandardCharsets.UTF_8);
        private int pos = 0;

        GeneratedCatalogStream(int totalRows) {
            this.totalRows = totalRows;
        }

        @Override
        public int read() {
            if (pos >= buffer.length && !refill()) {
                return -1;
            }
            return buffer[pos++] & 0xFF;
        }

        @Override
        public int read(byte[] b, int off, int len) {
            if (pos >= buffer.length && !refill()) {
                return -1;
            }
            int count = Math.min(len, buffer.length - pos);
            System.arraycopy(buffer, pos, b, off, count);
            pos += count;
            return count;
        }

        private boolean refill() {
            if (nextRow > totalRows) {
                return false;
            }
            StringBuilder chunk = new StringBuilder();
            for (int i = 0; i < 1000 && nextRow <= totalRows; i++, nextRow++) {
                chunk.append("SKU-").append(nextRow)
                        .append(",Product ").append(nextRow)
                        .append(",19.99\n");
            }
            buffer = chunk.toString().getBytes(StandardCharsets.UTF_8);
            pos = 0;
            return true;
        }
    }
}
