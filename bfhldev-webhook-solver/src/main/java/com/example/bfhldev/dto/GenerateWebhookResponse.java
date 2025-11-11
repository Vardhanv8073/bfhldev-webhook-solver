package com.example.bfhldev.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Expected fields from the generateWebhook response.
 * Using @JsonIgnoreProperties(ignoreUnknown=true) to tolerate extra fields.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class GenerateWebhookResponse {
    private String webhook;
    private String accessToken;

    public GenerateWebhookResponse() {}

    public String getWebhook() {
        return webhook;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setWebhook(String webhook) {
        this.webhook = webhook;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }
}
