package org.example.providers.telegram;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Real HTTP client for Telegram Bot API.
 *
 * Uses java.net.http.HttpClient (Java 11+) for making actual HTTP requests.
 *
 * API Documentation: https://core.telegram.org/bots/api#sendmessage
 */
public class TelegramHttpClient {

    private static final String API_BASE_URL = "https://api.telegram.org/bot";
    private static final Duration TIMEOUT = Duration.ofSeconds(30);

    private final String botToken;
    private final HttpClient httpClient;
    private final Gson gson;

    public TelegramHttpClient(String botToken) {
        this.botToken = botToken;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(TIMEOUT)
                .build();
        this.gson = new Gson();
    }

    /**
     * Sends a message via Telegram Bot API.
     *
     * @param chatId Telegram chat ID
     * @param text Message text
     * @param parseMode Optional parse mode (Markdown, HTML)
     * @param disableNotification Optional silent notification
     * @return response from Telegram API
     */
    public TelegramResponse sendMessage(String chatId, String text, String parseMode, Boolean disableNotification) {
        try {
            // Build request payload
            JsonObject payload = new JsonObject();
            payload.addProperty("chat_id", chatId);
            payload.addProperty("text", text);
            if (parseMode != null) {
                payload.addProperty("parse_mode", parseMode);
            }
            if (disableNotification != null) {
                payload.addProperty("disable_notification", disableNotification);
            }

            String jsonPayload = gson.toJson(payload);

            // Build HTTP request
            String url = API_BASE_URL + botToken + "/sendMessage";
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .timeout(TIMEOUT)
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            // Log request (development)
            System.out.println("╔════════════════════════════════════════════════════════╗");
            System.out.println("║            REAL TELEGRAM API REQUEST                   ║");
            System.out.println("╠════════════════════════════════════════════════════════╣");
            System.out.println("  🤖 Bot:     " + maskToken(botToken));
            System.out.println("  💬 Chat ID: " + chatId);
            System.out.println("  📝 Message: " + truncate(text, 60));
            if (parseMode != null) {
                System.out.println("  🎨 Format:  " + parseMode);
            }

            // Send request
            HttpResponse<String> httpResponse = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            // Parse response
            JsonObject responseJson = gson.fromJson(httpResponse.body(), JsonObject.class);
            boolean ok = responseJson.get("ok").getAsBoolean();

            System.out.println("  ✅ Status:  " + httpResponse.statusCode() + " " + (ok ? "OK" : "ERROR"));
            System.out.println("╚════════════════════════════════════════════════════════╝");
            System.out.println();

            if (ok) {
                JsonObject result = responseJson.getAsJsonObject("result");
                int messageId = result.get("message_id").getAsInt();
                return TelegramResponse.success(messageId);
            } else {
                int errorCode = responseJson.get("error_code").getAsInt();
                String description = responseJson.get("description").getAsString();
                return TelegramResponse.error(errorCode, description);
            }

        } catch (Exception e) {
            System.err.println("❌ Telegram API error: " + e.getMessage());
            return TelegramResponse.error(0, "HTTP request failed: " + e.getMessage());
        }
    }

    private String maskToken(String token) {
        if (token == null || token.length() < 10) return "***";
        return token.substring(0, 8) + "..." + token.substring(token.length() - 4);
    }

    private String truncate(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength - 3) + "...";
    }

    /**
     * Response object from Telegram API
     */
    public static class TelegramResponse {
        private final boolean ok;
        private final Integer messageId;
        private final Integer errorCode;
        private final String errorDescription;

        private TelegramResponse(boolean ok, Integer messageId, Integer errorCode, String errorDescription) {
            this.ok = ok;
            this.messageId = messageId;
            this.errorCode = errorCode;
            this.errorDescription = errorDescription;
        }

        public static TelegramResponse success(int messageId) {
            return new TelegramResponse(true, messageId, null, null);
        }

        public static TelegramResponse error(int errorCode, String description) {
            return new TelegramResponse(false, null, errorCode, description);
        }

        public boolean isOk() {
            return ok;
        }

        public Integer getMessageId() {
            return messageId;
        }

        public Integer getErrorCode() {
            return errorCode;
        }

        public String getErrorDescription() {
            return errorDescription;
        }
    }
}