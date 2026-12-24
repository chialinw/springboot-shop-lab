# Shop — Setup Instructions

A Maven / Spring Boot application (main class: `example.ShopApplication`).
Please set it up and verify it runs before the session.

## Prerequisites

- JDK 17 or above
- Maven 3.8 or above (or use the Maven bundled with your IDE)
- An IDE of your choice: Eclipse, IntelliJ IDEA, or VS Code

## Import into your IDE

- **Eclipse:** File → Import → Maven → Existing Maven Projects → select this
  folder (the one containing `pom.xml`) → Finish. Wait for dependencies to
  download. Confirm the project JRE is JDK 17+ under
  Window → Preferences → Java → Installed JREs.
- **IntelliJ IDEA:** File → Open → select `pom.xml` → Open as Project.
  Confirm the Project SDK is JDK 17+ under File → Project Structure.
- **VS Code:** install the Extension Pack for Java, then File → Open Folder
  and select this folder. Confirm the Java runtime is JDK 17+.

If the IDE reports "Could not find or load main class
example.ShopApplication", the project was not imported as a Maven project or
dependencies have not finished downloading. Re-import as above, check the
Problems/Errors view, then clean and rebuild.

## Restrict max memory

The application must be run with a capped heap. Add this VM argument to the
run configuration for `example.ShopApplication`:

```
-Xmx128m
```

- **Eclipse:** Run → Run Configurations → your Java Application →
  Arguments tab → VM arguments → enter `-Xmx128m` → Apply.
- **IntelliJ IDEA:** Run → Edit Configurations → your configuration →
  Modify options → Add VM options → enter `-Xmx128m`.
- **VS Code:** in `.vscode/launch.json`, add `"vmArgs": "-Xmx128m"` to the
  launch configuration.
- **Command line:** `mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xmx128m"`

## Run and verify

Start `example.ShopApplication`. The app listens on port 8080 (if you see
"Port 8080 was already in use", stop the previous run first).

Verify it is running by opening:

```
http://localhost:8080/actuator/health
```

Expected result (HTTP 200):

```json
{
  "status": "UP",
  "components": {
    "db": { "status": "UP", "details": { "database": "H2", "validationQuery": "isValid()" } },
    "diskSpace": { "status": "UP", "details": { "...": "..." } },
    "ping": { "status": "UP" }
  }
}
```

The key check is `"status": "UP"` at the top level. Component details such
as disk space numbers will differ on your machine.

## AI Assistance

You may use AI assistance (for example, Copilot) only when the interviewer tells you to.

## URL Rewrite Controller

Implement the URL rewrite rules in `example.rewrite.RewriteController`,
which already maps `GET /legacy/**`.

| Old URL | New URL | Status |
|---|---|---|
| `/legacy/product?id=123` | `/products/123` | 301 |
| `/legacy/category/Shoes` | `/categories/shoes` | 301 |
| `/legacy/search?q=red+shoes` | `/search?query=red+shoes` | 302 |
| anything else under `/legacy/**` | — | 404 |

Other query parameters are preserved. For example,
`/legacy/product?id=123&utm_source=email` redirects to
`/products/123?utm_source=email`.
