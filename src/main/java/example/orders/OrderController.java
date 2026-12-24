package example.orders;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /** Orders belonging to the signed-in user (X-User-Id header). */
    @GetMapping("/my")
    public List<OrderService.Order> myOrders(@RequestHeader("X-User-Id") long userId) {
        return orderService.findByOwner(userId);
    }

    /** Looks up orders by user id. */
    @GetMapping("/by-user")
    public List<OrderService.Order> ordersByUser(
            @RequestHeader("X-User-Id") long loggedInUserId,
            @RequestParam long userId) {
        return orderService.findByOwner(userId);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderService.Order> getOrder(
            @RequestHeader("X-User-Id") long userId,
            @PathVariable long orderId) {
        return orderService.findById(orderId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
