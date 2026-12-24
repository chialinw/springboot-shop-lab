package example.catalog;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Imports a product catalog from an uploaded CSV file.
 *
 * Expected format, one product per line:
 * sku,name,price
 * SKU-1,Wireless Mouse,19.99
 */
@Service
public class ProductImportService {

    private static final Logger log = LoggerFactory.getLogger(ProductImportService.class);

    /**
     * Imports all products from the CSV stream.
     *
     * @return the number of products imported
     */
    public int importProducts(InputStream input) throws IOException {
        byte[] bytes = input.readAllBytes();
        String content = new String(bytes, StandardCharsets.UTF_8);
        String[] lines = content.split("\n");

        int imported = 0;
        for (String line : lines) {
            if (line.isBlank() || line.startsWith("sku,")) {
                continue;
            }
            String[] fields = line.split(",");
            if (fields.length != 3) {
                continue;
            }
            saveProduct(fields[0].trim(), fields[1].trim(), fields[2].trim());
            imported++;
        }
        log.info("Imported {} products", imported);
        return imported;
    }

    /** Simulates saving one product to the database. */
    private void saveProduct(String sku, String name, String price) {
        // In the real shop this inserts/updates a row in the product table.
    }
}
