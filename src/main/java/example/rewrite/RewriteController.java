package example.rewrite;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class RewriteController {

    @GetMapping("/legacy/**")
    public ResponseEntity<Void> rewrite(HttpServletRequest request) {
        // TODO: implement the URL rewrite rules
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
