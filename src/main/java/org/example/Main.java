package org.example;

import org.example.core.Notifier;
import org.example.core.notification.response.NotificationResponse;
import org.example.providers.email.EmailNotification;
import org.example.providers.email.EmailProvider;
import org.example.providers.slack.SlackNotification;
import org.example.providers.slack.SlackProvider;
import org.example.providers.telegram.TelegramNotification;
import org.example.providers.telegram.TelegramProvider;

import java.util.Map;

/**
 * Demo application showing the notification library.
 * Demonstrates:
 * 1. Generic approach (Python notifiers style)
 * 2. Type-safe approach (compile-time validated)
 * 3. Multiple providers (Slack, Email, Telegram)
 */
public class Main {

     static void main() {
        printHeader();

        // List available providers
        System.out.println("📋 Available providers: " + Notifier.listProviders());
        System.out.println();

        // Check if Telegram is configured
        boolean hasTelegram = Notifier.hasProvider("telegram");
        if (!hasTelegram) {
            System.out.println("⚠️  Telegram not configured (set TELEGRAM_BOT_TOKEN)");
            System.out.println();
        }

        // ═══════════════════════════════════════════════════════════
        // Slack Examples (Simulated)
        // ═══════════════════════════════════════════════════════════

        slackGenericExample();
        slackTypeSafeExample();

        // ═══════════════════════════════════════════════════════════
        // Email Examples (Simulated)
        // ═══════════════════════════════════════════════════════════

        emailGenericExample();
        emailTypeSafeExample();

        // ═══════════════════════════════════════════════════════════
        // Telegram Examples (REAL API if configured)
        // ═══════════════════════════════════════════════════════════

        if (hasTelegram) {
            telegramGenericExample();
            telegramTypeSafeExample();
            telegramMarkdownExample();
        }

        // ═══════════════════════════════════════════════════════════
        // Error Handling
        // ═══════════════════════════════════════════════════════════

        errorHandlingExample();

        printFooter(hasTelegram);
    }

    private static void slackGenericExample() {
        printSection("SLACK: Generic Approach (Simulated)");

        NotificationResponse response = Notifier.notify("slack",
                Map.of(
                        "message", "🚀 Hello from Notification Library!",
                        "webhook_url", "https://hooks.slack.com/services/T00000000/B00000000/XXXXXXXXXXXX"
                )
        );

        printResponse(response);
    }

    private static void slackTypeSafeExample() {
        printSection("SLACK: Type-Safe Approach (Simulated)");

        SlackNotification notification = SlackNotification.builder()
                .message("📢 Type-safe Slack notification!")
                .webhookUrl("https://hooks.slack.com/services/T00000000/B00000000/XXXXXXXXXXXX")
                .username("Java Bot")
                .iconEmoji(":robot_face:")
                .channel("#general")
                .build();

        SlackProvider provider = (SlackProvider) Notifier.get("slack");
        NotificationResponse response = provider.send(notification);

        printResponse(response);
    }

    private static void emailGenericExample() {
        printSection("EMAIL: Generic Approach (Simulated)");

        NotificationResponse response = Notifier.notify("email",
                Map.of(
                        "message", "Welcome to our service! We're excited to have you.",
                        "to", "user@example.com",
                        "from", "noreply@example.com",
                        "subject", "Welcome to Notification Library"
                )
        );

        printResponse(response);
    }

    private static void emailTypeSafeExample() {
        printSection("EMAIL: Type-Safe Approach (Simulated)");

        EmailNotification notification = EmailNotification.builder()
                .message("This is a test email with CC recipients.\n\nBest regards,\nNotification Library")
                .to("user@example.com")
                .from("noreply@myapp.com")
                .subject("Test Email with CC")
                .addCc("manager@example.com")
                .addCc("team@example.com")
                .build();

        EmailProvider provider = (EmailProvider) Notifier.get("email");
        NotificationResponse response = provider.send(notification);

        printResponse(response);
    }

    private static void telegramGenericExample() {
        printSection("TELEGRAM: Generic Approach (REAL API ✨)");

        NotificationResponse response = Notifier.notify("telegram",
                Map.of(
                        "message", "🎉 Hello from Java Notification Library!\n\nThis is a REAL message sent via Telegram Bot API!"
                )
                // chat_id will be taken from TELEGRAM_DEFAULT_CHAT_ID env var
        );

        printResponse(response);
    }

    private static void telegramTypeSafeExample() {
        printSection("TELEGRAM: Type-Safe Approach (REAL API ✨)");

        String chatId = System.getenv("TELEGRAM_DEFAULT_CHAT_ID");
        if (chatId == null) {
            System.out.println("⚠️  Set TELEGRAM_DEFAULT_CHAT_ID to use type-safe API");
            System.out.println();
            return;
        }

        TelegramNotification notification = TelegramNotification.builder()
                .message("📢 Type-safe Telegram notification!\n\nSent from Java with compile-time validation.")
                .chatId(chatId)
                .build();

        TelegramProvider provider = (TelegramProvider) Notifier.get("telegram");
        NotificationResponse response = provider.send(notification);

        printResponse(response);
    }

    private static void telegramMarkdownExample() {
        printSection("TELEGRAM: Markdown Formatting (REAL API ✨)");

        String chatId = System.getenv("TELEGRAM_DEFAULT_CHAT_ID");
        if (chatId == null) {
            System.out.println("⚠️  Set TELEGRAM_DEFAULT_CHAT_ID");
            System.out.println();
            return;
        }

        TelegramNotification notification = TelegramNotification.builder()
                .message("*Bold text*\n_Italic text_\n`Code`\n```\nCode block\n```")
                .chatId(chatId)
                .markdown()  // Enable Markdown parsing
                .build();

        TelegramProvider provider = (TelegramProvider) Notifier.get("telegram");
        NotificationResponse response = provider.send(notification);

        printResponse(response);
    }

    private static void errorHandlingExample() {
        printSection("ERROR HANDLING: Missing Required Field");

        NotificationResponse response = Notifier.notify("email",
                Map.of(
                        "message", "This will fail",
                        "from", "noreply@example.com",
                        "subject", "Test"
                )
        );

        System.out.println("📊 Response: " + response);
        System.out.println("   ✗ Success: " + response.isSuccess());
        System.out.println("   ✗ Error: " + response.getErrorMessage());
        System.out.println();
    }

    // ═══════════════════════════════════════════════════════════
    // Helper Methods
    // ═══════════════════════════════════════════════════════════

    private static void printHeader() {
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║     NOTIFICATION LIBRARY - DEMO                          ║");
        System.out.println("║     Slack (simulated) + Email (simulated) + Telegram    ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private static void printSection(String title) {
        System.out.println("┌─────────────────────────────────────────────────────────┐");
        System.out.println("│ " + title);
        System.out.println("└─────────────────────────────────────────────────────────┘");
        System.out.println();
    }

    private static void printResponse(NotificationResponse response) {
        System.out.println("📊 Response: " + response);
        System.out.println("   ✓ Success: " + response.isSuccess());
        if (response.isSuccess()) {
            System.out.println("   ✓ Message ID: " + response.getMessageId());
        }
        System.out.println();
    }

    private static void printFooter(boolean hasTelegram) {
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║                    DEMO COMPLETED                        ║");
        System.out.println("║                                                          ║");
        System.out.println("║  ✓ Slack provider (simulated)                           ║");
        System.out.println("║  ✓ Email provider (simulated)                           ║");
        if (hasTelegram) {
            System.out.println("║  ✓ Telegram provider (REAL API) ✨                      ║");
        } else {
            System.out.println("║  ⚠ Telegram not configured                              ║");
        }
        System.out.println("║  ✓ Generic and type-safe approaches                     ║");
        System.out.println("║                                                          ║");
        System.out.println("║  To enable Telegram:                                     ║");
        System.out.println("║  export TELEGRAM_BOT_TOKEN=\"your_token\"                  ║");
        System.out.println("║  export TELEGRAM_DEFAULT_CHAT_ID=\"your_chat_id\"          ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
    }
}