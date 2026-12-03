package com.devtrack.webhook.controller;

import com.devtrack.common.response.ApiResult;
import com.devtrack.webhook.service.GitHubWebhookService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Receives and verifies GitHub webhook deliveries.
 */
@RestController
@RequestMapping("/api/webhooks")
public class GitHubWebhookController {

    private final GitHubWebhookService webhookService;

    public GitHubWebhookController(GitHubWebhookService webhookService) {
        this.webhookService = webhookService;
    }

    @PostMapping(
            value = "/github",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResult<Map<String, String>>> receiveGitHubWebhook(
            @RequestBody byte[] payload,
            @RequestHeader(value = "X-Hub-Signature-256", required = false) String signature,
            @RequestHeader(value = "X-GitHub-Event", required = false) String event,
            @RequestHeader(value = "X-GitHub-Delivery", required = false) String deliveryId
    ) {
        if (!webhookService.isConfigured()) {
            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(ApiResult.fail(
                            "WEBHOOK_NOT_CONFIGURED",
                            "GitHub webhook secret is not configured"
                    ));
        }

        if (!webhookService.verifySignature(payload, signature)) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResult.fail(
                            "INVALID_SIGNATURE",
                            "GitHub webhook signature verification failed"
                    ));
        }

        if (!StringUtils.hasText(event) || !StringUtils.hasText(deliveryId)) {
            return ResponseEntity
                    .badRequest()
                    .body(ApiResult.fail(
                            "INVALID_HEADERS",
                            "GitHub event and delivery headers are required"
                    ));
        }

        webhookService.processEvent(event, deliveryId, payload.length);

        return ResponseEntity.ok(
                ApiResult.ok(Map.of(
                        "message", "GitHub webhook received successfully",
                        "event", event,
                        "deliveryId", deliveryId
                ))
        );
    }
}

