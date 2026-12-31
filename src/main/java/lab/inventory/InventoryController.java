package lab.inventory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/stock")
    public Map<String, Object> stock() {
        return Map.of("stock", inventoryService.getStock());
    }

    @PostMapping("/purchase")
    public ResponseEntity<Map<String, Object>> purchase() {
        boolean purchased = inventoryService.purchase();
        Map<String, Object> body = Map.of(
                "purchased", purchased,
                "remainingStock", inventoryService.getStock());
        return ResponseEntity.status(purchased ? HttpStatus.OK : HttpStatus.CONFLICT).body(body);
    }

    @PostMapping("/reset")
    public Map<String, Object> reset(@RequestParam(name = "stock", defaultValue = "10") int stock) {
        inventoryService.reset(stock);
        return Map.of("stock", inventoryService.getStock());
    }

    /** Runs a batch of simultaneous purchase attempts and reports the result. */
    @GetMapping("/demo")
    public Map<String, Object> demo() throws Exception {
        int initialStock = 10;
        int attempts = 50;
        inventoryService.reset(initialStock);

        ExecutorService executor = Executors.newFixedThreadPool(attempts);
        CountDownLatch startGate = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();
        for (int i = 0; i < attempts; i++) {
            results.add(executor.submit(() -> {
                startGate.await();
                return inventoryService.purchase();
            }));
        }
        startGate.countDown(); // release all buyers at once

        int successes = 0;
        for (Future<Boolean> result : results) {
            if (result.get()) {
                successes++;
            }
        }
        executor.shutdown();

        return Map.of(
                "initialStock", initialStock,
                "attempts", attempts,
                "successfulPurchases", successes,
                "finalStock", inventoryService.getStock());
    }
}
