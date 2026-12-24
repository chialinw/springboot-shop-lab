package example.history;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class OrderHistoryDataLoader implements CommandLineRunner {

    private final PurchaseOrderRepository orderRepository;
    private final PurchaseItemRepository itemRepository;

    public OrderHistoryDataLoader(PurchaseOrderRepository orderRepository,
                                  PurchaseItemRepository itemRepository) {
        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
    }

    @Override
    public void run(String... args) {
        if (orderRepository.count() > 0) {
            return;
        }
        List<String> products = List.of(
                "Wireless Mouse", "Mechanical Keyboard", "USB-C Monitor",
                "Laptop Stand", "Noise Cancelling Headphones");
        for (int i = 1; i <= 20; i++) {
            PurchaseOrder order = orderRepository.save(
                    new PurchaseOrder("Customer " + i, LocalDate.now().minusDays(i)));
            for (int j = 0; j < 3; j++) {
                itemRepository.save(new PurchaseItem(
                        products.get((i + j) % products.size()), 1, 19.99 + j * 10, order));
            }
        }
    }
}
