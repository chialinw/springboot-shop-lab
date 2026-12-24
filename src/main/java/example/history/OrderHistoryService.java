package example.history;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import java.util.Map;

@Service
public class OrderHistoryService {

    private final PurchaseOrderRepository orderRepository;
    private final Statistics statistics;

    public OrderHistoryService(PurchaseOrderRepository orderRepository,
                               EntityManagerFactory entityManagerFactory) {
        this.orderRepository = orderRepository;
        this.statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> orderHistory() {
        statistics.clear();

        List<PurchaseOrder> orders = orderRepository.findAll();
        List<Map<String, Object>> result = orders.stream()
                .map(order -> Map.<String, Object>of(
                        "orderId", order.getId(),
                        "customerName", order.getCustomerName(),
                        "orderDate", String.valueOf(order.getOrderDate()),
                        "items", order.getItems().stream()
                                .map(item -> Map.<String, Object>of(
                                        "productName", item.getProductName(),
                                        "quantity", item.getQuantity(),
                                        "price", item.getPrice()))
                                .toList()))
                .toList();

        return Map.of(
                "orderCount", result.size(),
                "queryCount", statistics.getPrepareStatementCount(),
                "orders", result);
    }
}
