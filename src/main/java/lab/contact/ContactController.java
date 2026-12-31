package lab.contact;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class ContactController {

    private final ContactService contactService;
    private final PhoneNumberCache cache;

    public ContactController(ContactService contactService, PhoneNumberCache cache) {
        this.contactService = contactService;
        this.cache = cache;
    }

    @GetMapping("/{userId}/phone-numbers")
    public ResponseEntity<List<String>> getPhoneNumbers(@PathVariable("userId") long userId) {
        List<String> phoneNumbers = contactService.getPhoneNumbers(userId);
        if (phoneNumbers.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(phoneNumbers);
    }

    /** Shows which users are currently in the cache. */
    @GetMapping("/cache")
    public Map<String, Object> cacheContents() {
        return Map.of(
                "maxUsers", cache.maxUsers(),
                "userCount", cache.userCount(),
                "cachedUsers", cache.cachedUserIds());
    }
}
