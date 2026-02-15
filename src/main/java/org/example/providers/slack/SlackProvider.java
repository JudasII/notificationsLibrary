package org.example.providers.slack;

import org.example.core.notification.Notification;
import org.example.core.notification.provider.NotificationProvider;
import org.example.core.notification.response.NotificationResponse;
import org.example.core.notification.response.NotificationResponseImpl;

import java.util.UUID;

public class SlackProvider implements NotificationProvider<Notification> {

    private static final String PROVIDER_NAME = "slack";
    private final SlackHttpClient httpClient;

    public SlackProvider() {
        this.httpClient = new SlackHttpClient();
    }

    // Constructor for dependency injection (testing)
    public SlackProvider(SlackHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    @Override
    public String getName() {
        return PROVIDER_NAME;
    }

    @Override
    public NotificationResponse send(Notification notification) {
        try {
            // 1. Validate required fields
            String webhookUrl = notification.getMetadataAsString("webhook_url");
            if (webhookUrl == null || webhookUrl.isBlank()) {
                return NotificationResponseImpl.failure(PROVIDER_NAME,
                        "Missing required field: 'webhook_url'");
            }

            // 2. Build Slack-specific payload
            String payload = buildSlackPayload(notification);

            // 3. Send to Slack
            SlackHttpClient.SlackResponse response = httpClient.post(webhookUrl, payload);

            // 4. Handle response
            if (response.isSuccess()) {
                String messageId = generateMessageId();
                return NotificationResponseImpl.success(PROVIDER_NAME, messageId);
            } else {
                return NotificationResponseImpl.failure(PROVIDER_NAME,
                        "Slack API returned status: " + response.getStatusCode());
            }

        } catch (Exception e) {
            return NotificationResponseImpl.failure(PROVIDER_NAME,
                    "Error sending notification: " + e.getMessage());
        }
    }

    /**
     * Type-safe send method for SlackNotification.
     * Provides compile-time safety for Slack-specific fields.
     */
    public NotificationResponse send(SlackNotification notification) {
        // Delegate to generic send method
        return send((Notification) notification);
    }

    /**
     * Builds Slack webhook JSON payload.
     *
     * Slack webhook expects JSON like:
     * {
     *   "text": "Hello, World!",
     *   "username": "Bot Name",
     *   "icon_emoji": ":ghost:",
     *   "channel": "#general"
     * }
     */
    private String buildSlackPayload(Notification notification) {
        StringBuilder json = new StringBuilder();
        json.append("{");

        // Required: message text
        json.append("\"text\":\"").append(escapeJson(notification.getMessage())).append("\"");

        // Optional: custom username
        String username = notification.getMetadataAsString("username");
        if (username != null) {
            json.append(",\"username\":\"").append(escapeJson(username)).append("\"");
        }

        // Optional: custom emoji
        String iconEmoji = notification.getMetadataAsString("icon_emoji");
        if (iconEmoji != null) {
            json.append(",\"icon_emoji\":\"").append(escapeJson(iconEmoji)).append("\"");
        }

        // Optional: channel override
        String channel = notification.getMetadataAsString("channel");
        if (channel != null) {
            json.append(",\"channel\":\"").append(escapeJson(channel)).append("\"");
        }

        json.append("}");
        return json.toString();
    }

    /**
     * Escapes special characters for JSON strings
     */
    private String escapeJson(String text) {
        if (text == null) return "";
        return text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    /**
     * Generates a simulated message ID.
     * In a real implementation, Slack would provide this.
     */
    private String generateMessageId() {
        return "slack-" + UUID.randomUUID().toString().substring(0, 8);
    }

}
