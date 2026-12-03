
package com.devtrack.webhook.controller;

import com.devtrack.common.config.SecurityConfig;
import com.devtrack.webhook.service.GitHubWebhookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GitHubWebhookController.class)
@Import(SecurityConfig.class)
class GitHubWebhookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GitHubWebhookService webhookService;

    @Test
    void receiveGitHubWebhook_WhenNotConfigured_ShouldReturnServiceUnavailable()
            throws Exception {

        when(webhookService.isConfigured()).thenReturn(false);

        mockMvc.perform(post("/api/webhooks/github").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("WEBHOOK_NOT_CONFIGURED"));

        verify(webhookService, never()).processEvent(any(), any(), anyInt());
    }

    @Test
    void receiveGitHubWebhook_WhenSignatureInvalid_ShouldReturnUnauthorized()
            throws Exception {

        byte[] payload = "{\"zen\":\"keep it simple\"}".getBytes(StandardCharsets.UTF_8);

        when(webhookService.isConfigured()).thenReturn(true);
        when(webhookService.verifySignature(payload, "sha256=bad")).thenReturn(false);

        mockMvc.perform(post("/api/webhooks/github").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Hub-Signature-256", "sha256=bad")
                        .content(payload))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("INVALID_SIGNATURE"));

        verify(webhookService, never()).processEvent(any(), any(), anyInt());
    }

    @Test
    void receiveGitHubWebhook_WhenHeadersMissing_ShouldReturnBadRequest()
            throws Exception {

        byte[] payload = "{\"zen\":\"keep it simple\"}".getBytes(StandardCharsets.UTF_8);

        when(webhookService.isConfigured()).thenReturn(true);
        when(webhookService.verifySignature(payload, "sha256=valid")).thenReturn(true);

        mockMvc.perform(post("/api/webhooks/github").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Hub-Signature-256", "sha256=valid")
                        .header("X-GitHub-Event", "ping")
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("INVALID_HEADERS"));

        mockMvc.perform(post("/api/webhooks/github").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Hub-Signature-256", "sha256=valid")
                        .header("X-GitHub-Delivery", "del-1")
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_HEADERS"));

        verify(webhookService, never()).processEvent(any(), any(), anyInt());
    }

    @Test
    void receiveGitHubWebhook_WhenValid_ShouldProcessEventAndReturnOk()
            throws Exception {

        byte[] payload = "{\"zen\":\"keep it simple\"}".getBytes(StandardCharsets.UTF_8);

        when(webhookService.isConfigured()).thenReturn(true);
        when(webhookService.verifySignature(payload, "sha256=valid")).thenReturn(true);

        mockMvc.perform(post("/api/webhooks/github").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Hub-Signature-256", "sha256=valid")
                        .header("X-GitHub-Event", "ping")
                        .header("X-GitHub-Delivery", "del-123")
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.message")
                        .value("GitHub webhook received successfully"))
                .andExpect(jsonPath("$.data.event").value("ping"))
                .andExpect(jsonPath("$.data.deliveryId").value("del-123"));

        verify(webhookService).processEvent(eq("ping"), eq("del-123"), eq(payload.length));
    }
}
