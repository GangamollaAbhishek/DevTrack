
package com.devtrack.webhook.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.GeneralSecurityException;
import java.util.HexFormat;

@Service
public class GitHubWebhookService {

    private static final Logger log =
            LoggerFactory.getLogger(GitHubWebhookService.class);

    @Value("${github.webhook.secret:}")
    private String webhookSecret;

    public boolean isConfigured() {
        return webhookSecret != null && !webhookSecret.isBlank();
    }

    public boolean verifySignature(byte[] payload, String signature) {

        if (!isConfigured() || signature == null
                || !signature.startsWith("sha256=")) {
            return false;
        }

        try {
            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec secretKey = new SecretKeySpec(
                    webhookSecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );

            mac.init(secretKey);

            String expectedSignature =
                    "sha256=" + HexFormat.of().formatHex(mac.doFinal(payload));

            return MessageDigest.isEqual(
                    expectedSignature.getBytes(StandardCharsets.US_ASCII),
                    signature.getBytes(StandardCharsets.US_ASCII)
            );

        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException(
                    "Unable to verify GitHub webhook signature", ex
            );
        }
    }

    public void processEvent(String event, String deliveryId, int payloadSize) {

        // Do not log the complete payload or webhook secret.
        log.info(
                "Verified GitHub webhook received: event={}, deliveryId={}, payloadBytes={}",
                event, deliveryId, payloadSize
        );
    }
}
