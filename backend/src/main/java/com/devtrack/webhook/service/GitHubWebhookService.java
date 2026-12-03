package com.devtrack.webhook.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;

/**
 * Verifies GitHub webhook HMAC-SHA256 signatures and processes verified events.
 */
@Service
public class GitHubWebhookService {

    private static final Logger log = LoggerFactory.getLogger(GitHubWebhookService.class);
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String SIGNATURE_PREFIX = "sha256=";

    private final String webhookSecret;

    public GitHubWebhookService(@Value("${github.webhook.secret:}") String webhookSecret) {
        this.webhookSecret = webhookSecret;
    }

    public boolean isConfigured() {
        return webhookSecret != null && !webhookSecret.isBlank();
    }

    public boolean verifySignature(byte[] payload, String signature) {
        if (!isConfigured() || payload == null || signature == null
                || !signature.startsWith(SIGNATURE_PREFIX)) {
            return false;
        }

        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            SecretKeySpec secretKey = new SecretKeySpec(
                    webhookSecret.getBytes(StandardCharsets.UTF_8),
                    HMAC_ALGORITHM
            );
            mac.init(secretKey);

            String expectedSignature = SIGNATURE_PREFIX + HexFormat.of().formatHex(mac.doFinal(payload));
            return MessageDigest.isEqual(
                    expectedSignature.getBytes(StandardCharsets.US_ASCII),
                    signature.getBytes(StandardCharsets.US_ASCII)
            );
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Unable to verify GitHub webhook signature", ex);
        }
    }

    public void processEvent(String event, String deliveryId, int payloadSize) {
        // Sanitize header values to prevent log injection; never log payload or secret.
        log.info(
                "Verified GitHub webhook received: event={}, deliveryId={}, payloadBytes={}",
                sanitizeForLog(event),
                sanitizeForLog(deliveryId),
                payloadSize
        );
    }

    private String sanitizeForLog(String value) {
        return value == null ? "" : value.replaceAll("[\\r\\n]", "_");
    }
}

