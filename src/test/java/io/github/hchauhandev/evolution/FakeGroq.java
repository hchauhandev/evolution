package io.github.hchauhandev.evolution;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/** Stands in for Groq over real requests. It gives the same answer to everybody until it is told another one. */
final class FakeGroq implements AutoCloseable {

    private static final String SEVEN_STAGES = """
            {
              "choices": [
                {
                  "message": {
                    "role": "assistant",
                    "content": "{\\"title\\": \\"Piano\\", \\"stages\\": [\\"One\\", \\"Two\\", \\"Three\\", \\"Four\\", \\"Five\\", \\"Six\\", \\"Seven\\"]}"
                  },
                  "finish_reason": "stop"
                }
              ],
              "usage": { "prompt_tokens": 179, "completion_tokens": 111 },
              "x_groq": { "id": "req_fake" }
            }
            """;

    private final HttpServer server;

    private volatile int status = 200;

    FakeGroq() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/chat/completions", exchange -> {
            exchange.getRequestBody().readAllBytes();
            byte[] body = (status == 200 ? SEVEN_STAGES : "{}").getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
    }

    /** Switches AI on and makes the app call this object where it would call Groq. */
    String[] settings() {
        return new String[] {
            "--evolution.ai.enabled=true",
            "--evolution.groq.api-key=test-key",
            "--evolution.groq.base-url=http://localhost:" + server.getAddress().getPort()
        };
    }

    void answersWithStatus(int newStatus) {
        status = newStatus;
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
