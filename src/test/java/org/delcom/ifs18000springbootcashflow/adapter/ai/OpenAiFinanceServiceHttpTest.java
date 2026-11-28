package org.delcom.ifs18000springbootcashflow.adapter.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import org.delcom.ifs18000springbootcashflow.domain.exception.DomainException;
import org.junit.jupiter.api.Test;

class OpenAiFinanceServiceHttpTest {

    private static final String OK_BODY =
            "{\"choices\":[{\"message\":{\"content\":\"[{\\\"description\\\":\\\"Gaji\\\","
            + "\\\"amount\\\":5000000,\\\"type\\\":\\\"INCOME\\\"}]\"}}]}";

    private HttpServer start(int status, String body) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/chat/completions", exchange -> {
            exchange.getRequestBody().readAllBytes();
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length);
            try (var os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });
        server.start();
        return server;
    }

    @Test
    void httpTransportSuccess() throws Exception {
        HttpServer server = start(200, OK_BODY);
        try {
            String endpoint = "http://127.0.0.1:" + server.getAddress().getPort() + "/";
            OpenAiFinanceService service = new OpenAiFinanceService(endpoint, "key", "model");
            assertEquals(1, service.generateTransactions("gaji 5 juta").size());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void httpTransportErrorStatus() throws Exception {
        HttpServer server = start(500, "{}");
        try {
            String endpoint = "http://127.0.0.1:" + server.getAddress().getPort() + "/";
            OpenAiFinanceService service = new OpenAiFinanceService(endpoint, "key", "model");
            assertThrows(DomainException.class, () -> service.generateTransactions("gaji"));
        } finally {
            server.stop(0);
        }
    }
}
