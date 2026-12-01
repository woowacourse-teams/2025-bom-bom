package me.bombom.api.v1.subscribe.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import me.bombom.api.v1.subscribe.dto.UnsubscribePatterns;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.DefaultUriBuilderFactory;
import software.amazon.awssdk.services.lambda.LambdaClient;

class WebRiskRedirectTest {

    @Test
    void 검사_API가_리다이렉트하면_후속_요청과_람다_호출_없이_503을_반환한다() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        AtomicInteger lookups = new AtomicInteger();
        AtomicInteger redirects = new AtomicInteger();
        server.createContext("/v1/uris:search", exchange -> {
            try (exchange) {
                lookups.incrementAndGet();
                exchange.getResponseHeaders().add("Location", "/redirected");
                exchange.sendResponseHeaders(302, -1);
            }
        });
        server.createContext("/redirected", exchange -> {
            try (exchange) {
                redirects.incrementAndGet();
                byte[] body = "{}".getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, body.length);
                exchange.getResponseBody().write(body);
            }
        });
        server.start();
        try {
            String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
            RestClient.Builder builder = RestClient.builder().uriBuilderFactory(new DefaultUriBuilderFactory(baseUrl));
            WebRiskClient risk = new WebRiskClient(builder, "test-key", Duration.ofSeconds(3), Duration.ofSeconds(5));
            LambdaClient lambda = mock(LambdaClient.class);
            PlaywrightClient playwright = new PlaywrightClient(new ObjectMapper(), lambda, risk);
            var patterns = new UnsubscribePatterns("unsubscribe", "success", "already", "error", List.of());

            var response = playwright.executeUnsubscribe("https://newsletter.example/unsubscribe", patterns);

            assertThat(lookups.get()).isEqualTo(1);
            assertThat(redirects.get()).isZero();
            assertThat(response.statusCode()).isEqualTo(503);
            verifyNoInteractions(lambda);
        } finally {
            server.stop(0);
        }
    }
}
