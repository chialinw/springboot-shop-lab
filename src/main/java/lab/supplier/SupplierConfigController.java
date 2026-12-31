package lab.supplier;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.Map;
import java.util.Properties;

@RestController
@RequestMapping("/api/supplier")
public class SupplierConfigController {

    /**
     * Accepts a supplier configuration in YAML format, for example:
     * supplier: Acme
     * leadTimeDays: 5
     * currency: USD
     */
    @PostMapping(value = "/config", consumes = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<Map<String, Object>> updateConfig(@RequestBody String yamlText) {
        Object parsed = new Yaml().load(yamlText);
        return ResponseEntity.ok(Map.of("status", "saved", "config", String.valueOf(parsed)));
    }

    @GetMapping("/config/version")
    public Map<String, Object> configLibraryVersion() {
        return Map.of("yamlLibraryVersion", yamlLibraryVersion());
    }

    private String yamlLibraryVersion() {
        String version = Yaml.class.getPackage().getImplementationVersion();
        if (version != null) {
            return version;
        }
        // Some launch setups (e.g. Eclipse) don't expose the jar manifest,
        // so fall back to the pom.properties inside the snakeyaml jar.
        try (InputStream in = Yaml.class.getResourceAsStream(
                "/META-INF/maven/org.yaml/snakeyaml/pom.properties")) {
            if (in != null) {
                Properties props = new Properties();
                props.load(in);
                return props.getProperty("version", "unknown");
            }
        } catch (Exception ignored) {
            // fall through to unknown
        }
        return "unknown";
    }
}
