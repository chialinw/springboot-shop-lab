package example.checkout;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Map;

@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {

    private static final Logger log = LoggerFactory.getLogger(CheckoutController.class);

    public record PaymentRequest(String username, String password, String cardNumber, double amount) {
    }

    private final PaymentService paymentService;

    public CheckoutController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/pay")
    public ResponseEntity<Map<String, Object>> pay(@RequestBody PaymentRequest request) {
        log.info("Payment attempt: username={}, password={}, cardNumber={}, amount={}",
                request.username(), request.password(), request.cardNumber(), request.amount());
        try {
            boolean approved = paymentService.processPayment(
                    request.username(), request.cardNumber(), request.amount());
            return ResponseEntity.ok(Map.of("status", approved ? "approved" : "declined"));
        } catch (Exception e) {
            StringWriter stackTrace = new StringWriter();
            e.printStackTrace(new PrintWriter(stackTrace));
            return ResponseEntity.internalServerError().body(Map.of(
                    "status", "error",
                    "error", e.getMessage(),
                    "stackTrace", stackTrace.toString()));
        }
    }
}
