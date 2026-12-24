package example.checkout;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private static final String PAYMENT_API_KEY = "sk_live_51H7exampleSecretKeyDoNotShare123456";

    public boolean processPayment(String username, String cardNumber, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Invalid amount " + amount + " for user " + username
                            + " (gateway key " + PAYMENT_API_KEY + ")");
        }
        log.info("Charging card {} amount {} via gateway", cardNumber, amount);
        // In the real shop this calls the payment gateway with PAYMENT_API_KEY.
        return true;
    }
}
