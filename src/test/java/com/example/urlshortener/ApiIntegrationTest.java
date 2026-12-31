package com.example.urlshortener;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jayway.jsonpath.JsonPath;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

// The application is started directly: Spring's JUnit extension requires JUnit 6.
@Testcontainers
class ApiIntegrationTest {

    private static final String LINKS = "/api/v1/links";

    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    private static ConfigurableApplicationContext context;
    private static String baseUrl;

    private final HttpClient client = HttpClient.newHttpClient();

    @BeforeAll
    static void startApplication() {
        context = SpringApplication.run(
                AppLauncher.class,
                "--server.port=0",
                "--spring.datasource.url=" + POSTGRES.getJdbcUrl(),
                "--spring.datasource.username=" + POSTGRES.getUsername(),
                "--spring.datasource.password=" + POSTGRES.getPassword(),
                "--app.jwt.secret=" + UUID.randomUUID());
        baseUrl = "http://localhost:" + context.getEnvironment().getProperty("local.server.port");
    }

    @AfterAll
    static void stopApplication() {
        context.close();
    }

    @Test
    void userCanManageAndFollowLinks() throws IOException, InterruptedException {
        String token = register("alice");

        HttpResponse<String> created = send(
                "POST", LINKS, token, "{\"originalUrl\":\"https://example.com/long/path\"}");
        assertEquals(201, created.statusCode());
        String code = JsonPath.read(created.body(), "$.shortCode");

        HttpResponse<String> redirect = send("GET", "/" + code, null, null);
        assertEquals(302, redirect.statusCode());
        assertEquals(
                "https://example.com/long/path",
                redirect.headers().firstValue("Location").orElseThrow());

        HttpResponse<String> statistics = send("GET", LINKS + "/" + code, token, null);
        assertEquals(1, JsonPath.<Integer>read(statistics.body(), "$.clickCount"));
        assertEquals("alice", JsonPath.read(statistics.body(), "$.createdBy"));

        HttpResponse<String> updated = send(
                "PUT", LINKS + "/" + code, token, "{\"originalUrl\":\"https://example.org\"}");
        assertEquals(200, updated.statusCode());
        assertEquals(1, JsonPath.<Integer>read(updated.body(), "$.clickCount"));

        assertEquals(1, linkCount(LINKS, token));
        assertEquals(1, linkCount(LINKS + "/active", token));

        assertEquals(204, send("DELETE", LINKS + "/" + code, token, null).statusCode());
        assertEquals(404, send("GET", "/" + code, null, null).statusCode());
    }

    @Test
    void userCannotSeeOrDeleteForeignLinks() throws IOException, InterruptedException {
        String owner = register("bob");
        String stranger = register("carol");
        HttpResponse<String> created = send(
                "POST", LINKS, owner, "{\"originalUrl\":\"https://example.com\"}");
        String code = JsonPath.read(created.body(), "$.shortCode");

        assertEquals(404, send("GET", LINKS + "/" + code, stranger, null).statusCode());
        assertEquals(404, send("DELETE", LINKS + "/" + code, stranger, null).statusCode());
        assertEquals(0, linkCount(LINKS, stranger));
    }

    @Test
    void invalidRequestsAreRejected() throws IOException, InterruptedException {
        String token = register("dave");
        String credentials = "{\"username\":\"dave\",\"password\":\"Passw0rdOk\"}";
        String wrong = "{\"username\":\"dave\",\"password\":\"Wrong0000\"}";
        String weak = "{\"username\":\"erin\",\"password\":\"weak\"}";

        assertEquals(200, send("POST", "/api/v1/auth/login", null, credentials).statusCode());
        assertEquals(401, send("POST", "/api/v1/auth/login", null, wrong).statusCode());
        assertEquals(409, send("POST", "/api/v1/auth/register", null, credentials).statusCode());
        assertEquals(400, send("POST", "/api/v1/auth/register", null, weak).statusCode());
        assertEquals(401, send("GET", LINKS, null, null).statusCode());
        assertEquals(
                400, send("POST", LINKS, token, "{\"originalUrl\":\"not-a-url\"}").statusCode());
    }

    @Test
    void apiDocumentationIsPublic() throws IOException, InterruptedException {
        HttpResponse<String> documentation = send("GET", "/v3/api-docs", null, null);

        assertEquals(200, documentation.statusCode());
        String version = JsonPath.read(documentation.body(), "$.openapi");
        assertTrue(version.startsWith("3.0"));
    }

    private String register(String username) throws IOException, InterruptedException {
        String body = "{\"username\":\"%s\",\"password\":\"Passw0rdOk\"}".formatted(username);
        HttpResponse<String> response = send("POST", "/api/v1/auth/register", null, body);
        assertEquals(201, response.statusCode());
        return JsonPath.read(response.body(), "$.token");
    }

    private int linkCount(String path, String token) throws IOException, InterruptedException {
        HttpResponse<String> response = send("GET", path, token, null);
        return JsonPath.<Integer>read(response.body(), "$.length()");
    }

    private HttpResponse<String> send(String method, String path, String token, String body)
            throws IOException, InterruptedException {
        HttpRequest.BodyPublisher publisher = body == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body);
        HttpRequest.Builder request = HttpRequest
                .newBuilder(URI.create(baseUrl + path))
                .header("Content-Type", "application/json")
                .method(method, publisher);
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
}
