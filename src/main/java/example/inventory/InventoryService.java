package example.inventory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Inventory: a fixed number of items available for purchase.
 * Each successful purchase decrements the stock by one.
 */
@Service
public class InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);

    private volatile int stock;

    public InventoryService(@Value("${inventory.initial-stock:10}") int initialStock) {
        this.stock = initialStock;
    }

    /**
     * Attempts to buy one item.
     *
     * @return true if the purchase succeeded, false if sold out
     */
    public boolean purchase() {
        if (stock > 0) {
            processPayment();
            stock--;
            log.info("Purchase succeeded, {} left", stock);
            return true;
        }
        log.info("Purchase rejected: sold out");
        return false;
    }

    /** Simulates the time taken to process a payment. */
    private void processPayment() {
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public int getStock() {
        return stock;
    }

    public void reset(int stock) {
        this.stock = stock;
    }
}
