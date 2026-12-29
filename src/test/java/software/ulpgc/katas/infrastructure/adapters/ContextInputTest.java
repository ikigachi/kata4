package software.ulpgc.katas.infrastructure.adapters;

import io.javalin.Javalin;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ContextInputTest {
    @Test
    void readsEachQueryParameterByName() throws IOException, InterruptedException {
        var server = Javalin.create(config -> config.routes.get("/parameters", context -> {
            var input = new ContextInput(context);
            context.result(input.get("title").asString() + " " + input.get("year").asInteger());
        })).start("127.0.0.1", 0);

        try (var client = HttpClient.newHttpClient()) {
            var uri = URI.create("http://127.0.0.1:" + server.port() + "/parameters?n=3&title=Matrix&year=1999");
            var request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(3)).build();
            var response = client.send(request, HttpResponse.BodyHandlers.ofString());

            assertEquals(200, response.statusCode());
            assertEquals("Matrix 1999", response.body());
        } finally {
            server.stop();
        }
    }
}
