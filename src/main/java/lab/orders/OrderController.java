package lab.orders;

import org.springframework.web.bind.annotation.GetMapping;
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
            @RequestParam("userId") long userId) {
        return orderService.findByOwner(userId);
    }

}
