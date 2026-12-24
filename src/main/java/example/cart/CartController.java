package example.cart;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    public record CartItem(long productId, int quantity, double unitPrice) {
    }

    public record CheckoutRequest(List<CartItem> items, double discountPercent) {
    }

    /** Server-side product catalog: product id -> price. */
    private static final Map<Long, Double> CATALOG_PRICES = Map.of(
            1L, 19.99,   // Wireless Mouse
            2L, 49.99,   // Mechanical Keyboard
            3L, 149.99,  // USB-C Monitor
            4L, 29.99,   // Laptop Stand
            5L, 89.99);  // Noise Cancelling Headphones

    @PostMapping("/checkout")
    public ResponseEntity<Map<String, Object>> checkout(@RequestBody CheckoutRequest request) {
        double subtotal = 0;
        for (CartItem item : request.items()) {
            subtotal += item.unitPrice() * item.quantity();
        }
        double total = subtotal * (1 - request.discountPercent() / 100.0);
        return ResponseEntity.ok(Map.of(
                "subtotal", round(subtotal),
                "discountPercent", request.discountPercent(),
                "total", round(total)));
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
