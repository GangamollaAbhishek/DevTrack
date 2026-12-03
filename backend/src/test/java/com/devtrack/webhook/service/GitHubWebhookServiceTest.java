package com.devtrack.webhook.service;

import org.junit.jupiter.api.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

/**
 * Unit tests for {@link GitHubWebhookService}.
 */
class GitHubWebhookServiceTest {

    private static final String SECRET = "test-webhook-secret";

    @Test
    void isConfigured_ShouldReflectWhetherSecretIsPresent() {
        assertThat(new GitHubWebhookService(null).isConfigured()).isFalse();
        assertThat(new GitHubWebhookService("   ").isConfigured()).isFalse();
        assertThat(new GitHubWebhookService(SECRET).isConfigured()).isTrue();
    }

    @Test
    void verifySignature_WhenValidSignature_ShouldReturnTrue() throws Exception {
        GitHubWebhookService service = new GitHubWebhookService(SECRET);
        byte[] payload = "{\"action\":\"opened\"}".getBytes(StandardCharsets.UTF_8);
        String signature = sign(payload, SECRET);

        assertThat(service.verifySignature(payload, signature)).isTrue();
    }

    @Test
    void verifySignature_WhenInvalidOrMissingInputs_ShouldReturnFalse() {
        GitHubWebhookService unconfigured = new GitHubWebhookService("");
        GitHubWebhookService configured = new GitHubWebhookService(SECRET);
        byte[] payload = "{\"action\":\"opened\"}".getBytes(StandardCharsets.UTF_8);

        assertThat(unconfigured.verifySignature(payload, "sha256=abc")).isFalse();
        assertThat(configured.verifySignature(null, "sha256=abc")).isFalse();
        assertThat(configured.verifySignature(payload, null)).isFalse();
        assertThat(configured.verifySignature(payload, "md5=abc")).isFalse();
        assertThat(configured.verifySignature(payload, "sha256=0000")).isFalse();
    }

    @Test
    void processEvent_ShouldHandleNormalAndControlCharacterHeaders() {
        GitHubWebhookService service = new GitHubWebhookService(SECRET);

        assertDoesNotThrow(() -> service.processEvent("push", "delivery-123", 42));
        assertDoesNotThrow(() -> service.processEvent("push\r\ninjected", null, 0));
        assertDoesNotThrow(() -> service.processEvent(null, "delivery-456", 10));
    }

    private String sign(byte[] payload, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return "sha256=" + HexFormat.of().formatHex(mac.doFinal(payload));
    }
}

