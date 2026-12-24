package example.contact;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContactService {

    private static final Logger log = LoggerFactory.getLogger(ContactService.class);

    private final UserPhoneRepository repository;
    private final PhoneNumberCache cache;

    public ContactService(UserPhoneRepository repository, PhoneNumberCache cache) {
        this.repository = repository;
        this.cache = cache;
    }

    /**
     * Returns the phone numbers for a user. On a cache miss the numbers are
     * loaded from the database and the cache is populated for next time.
     */
    public List<String> getPhoneNumbers(long userId) {
        return cache.get(userId)
                .map(numbers -> {
                    log.info("Cache hit: user {}", userId);
                    return numbers;
                })
                .orElseGet(() -> {
                    log.info("Cache miss: user {} (loading from database)", userId);
                    return loadAndCache(userId);
                });
    }

    private List<String> loadAndCache(long userId) {
        List<String> phoneNumbers = repository.findByUserIdOrderByIdAsc(userId).stream()
                .map(UserPhone::getPhoneNumber)
                .toList();
        if (!phoneNumbers.isEmpty()) {
            cache.put(userId, phoneNumbers);
        }
        return phoneNumbers;
    }
}
