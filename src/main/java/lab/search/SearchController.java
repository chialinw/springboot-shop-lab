package lab.search;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SearchController {

    @GetMapping(value = "/search", produces = MediaType.TEXT_HTML_VALUE)
    public String search(@RequestParam(name = "q", defaultValue = "") String q) {
        return """
                <!DOCTYPE html>
                <html>
                <head><title>Product Search</title></head>
                <body>
                <h1>Product Search</h1>
                <form method="get" action="/search">
                  <input type="text" name="q" value="%s">
                  <button type="submit">Search</button>
                </form>
                <p>Showing results for: %s</p>
                </body>
                </html>
                """.formatted(q, q);
    }
}
