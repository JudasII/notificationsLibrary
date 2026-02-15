package org.example.providers.slack;

/**
 * Simulated HTTP client for Slack webhook API.
 *
 * In a real implementation, this would use HttpClient to make actual POST requests.
 * For the MVP, we simulate the HTTP call with console output.
 *
 * Design Decision: Each provider has its own HTTP/API client layer.
 * This keeps provider-specific logic isolated.
 */
public class SlackHttpClient {

    /**
     * Simulates a POST request to Slack webhook URL.
     *
     * Real implementation would:
     * - Use java.net.http.HttpClient
     * - Set Content-Type: application/json
     * - Handle 200/404/500 responses
     * - Parse response body
     *
     * @param webhookUrl Slack webhook URL
     * @param jsonPayload JSON payload to send
     * @return simulated response
     */
    public SlackResponse post(String webhookUrl, String jsonPayload) {
        System.out.println("╔════════════════════════════════════════════════════════╗");
        System.out.println("║            SIMULATED HTTP REQUEST                     ║");
        System.out.println("╠════════════════════════════════════════════════════════╣");
        System.out.println("  🌐 Method:  POST");
        System.out.println("  🔗 URL:     " + maskWebhookUrl(webhookUrl));
        System.out.println("  📦 Payload: " + jsonPayload);
        System.out.println("  ✅ Status:  200 OK");
        System.out.println("  📨 Body:    ok");
        System.out.println("╚════════════════════════════════════════════════════════╝");
        System.out.println();

        // Simulate successful Slack response
        return new SlackResponse(200, "ok");
    }

    /**
     * Masks sensitive parts of webhook URL for logging
     */
    private String maskWebhookUrl(String url) {
        if (url == null || url.length() < 30) {
            return "***";
        }
        // Show only domain and mask the rest
        int lastSlash = url.lastIndexOf('/');
        if (lastSlash > 0) {
            return url.substring(0, lastSlash + 1) + "***";
        }
        return "***";
    }

    /**
     * Simple response object from Slack API
     */
    public static class SlackResponse {
        private final int statusCode;
        private final String body;

        public SlackResponse(int statusCode, String body) {
            this.statusCode = statusCode;
            this.body = body;
        }

        public int getStatusCode() {
            return statusCode;
        }

        public String getBody() {
            return body;
        }

        public boolean isSuccess() {
            return statusCode >= 200 && statusCode < 300;
        }
    }
}
