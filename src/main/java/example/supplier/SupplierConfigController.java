package example.supplier;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.yaml.snakeyaml.Yaml;

import java.util.Map;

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
        String version = Yaml.class.getPackage().getImplementationVersion();
        return Map.of("yamlLibraryVersion", version != null ? version : "unknown");
    }
}
