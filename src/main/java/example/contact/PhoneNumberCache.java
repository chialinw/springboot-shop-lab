package example.contact;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory cache of user phone numbers, keyed by user id.
 */
@Component
public class PhoneNumberCache {

    private static final Logger log = LoggerFactory.getLogger(PhoneNumberCache.class);

    private final int maxUsers;

    // Access-ordered map.
    private final LinkedHashMap<Long, List<String>> entries = new LinkedHashMap<>(16, 0.75f, true);

    private int recordCount = 0;

    public PhoneNumberCache(@Value("${contact.cache.max-users:100}") int maxUsers) {
        this.maxUsers = maxUsers;
    }

    public synchronized Optional<List<String>> get(long userId) {
        return Optional.ofNullable(entries.get(userId));
    }

    public synchronized void put(long userId, List<String> phoneNumbers) {
        List<String> previous = entries.remove(userId);
        if (previous != null) {
            recordCount -= previous.size();
        }

        // Make room if the cache is full.
        while (!entries.isEmpty() && recordCount + phoneNumbers.size() > maxUsers) {
            Map.Entry<Long, List<String>> eldest = entries.entrySet().iterator().next();
            entries.remove(eldest.getKey());
            recordCount -= eldest.getValue().size();
            log.info("Cache: user {} ({} numbers) removed to cache user {}",
                    eldest.getKey(), eldest.getValue().size(), userId);
        }

        entries.put(userId, List.copyOf(phoneNumbers));
        recordCount += phoneNumbers.size();
    }

    public synchronized boolean containsUser(long userId) {
        return entries.containsKey(userId);
    }

    /** Number of users currently cached. */
    public synchronized int userCount() {
        return entries.size();
    }

    /** Ids of the users currently cached. */
    public synchronized List<Long> cachedUserIds() {
        return new ArrayList<>(entries.keySet());
    }

    public int maxUsers() {
        return maxUsers;
    }

    public synchronized void clear() {
        entries.clear();
        recordCount = 0;
    }
}
