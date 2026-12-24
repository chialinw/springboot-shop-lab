package example.orders;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OrderService {

    public record Order(long id, long ownerId, String item, double total, String shippingAddress) {
    }

    private final Map<Long, Order> orders = new ConcurrentHashMap<>();

    public OrderService() {
        orders.put(1001L, new Order(1001L, 1L, "Wireless Mouse", 19.99, "12 Oak Street"));
        orders.put(1002L, new Order(1002L, 2L, "Mechanical Keyboard", 49.99, "48 Pine Avenue"));
        orders.put(1003L, new Order(1003L, 2L, "USB-C Monitor", 149.99, "48 Pine Avenue"));
    }

    public Optional<Order> findById(long orderId) {
        return Optional.ofNullable(orders.get(orderId));
    }

    public List<Order> findByOwner(long ownerId) {
        return orders.values().stream()
                .filter(order -> order.ownerId() == ownerId)
                .toList();
    }
}
