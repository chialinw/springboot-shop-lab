package lab.rewrite;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Implement the URL rewrite rules below. This controller already maps
 * GET /legacy/**.
 *
 *   Old URL                          New URL                Status
 *   /legacy/product?id=123           /products/123          301
 *   /legacy/category/Shoes           /categories/shoes      301
 *   /legacy/search?q=red+shoes       /search?query=red+shoes 302
 *   anything else under /legacy/**   -                      404
 *
 * Other query parameters are preserved. For example,
 * /legacy/product?id=123&utm_source=email redirects to
 * /products/123?utm_source=email.
 */
@RestController
public class RewriteController {

    @GetMapping("/legacy/**")
    public ResponseEntity<Void> rewrite(HttpServletRequest request) {
        // TODO: implement the URL rewrite rules
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
