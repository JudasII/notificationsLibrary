package org.example;

import org.example.core.Notifier;
import org.example.core.notification.response.NotificationResponse;

import java.util.HashMap;
import java.util.Map;

/**
 * Command Line Interface for the Notification Library.
 *
 * Designed for Docker usage and CI/CD pipelines.
 *
 * Usage:
 *   java -jar notificator.jar send telegram "message"
 *   java -jar notificator.jar send email "message" --to user@example.com --subject "Hi"
 *   java -jar notificator.jar list
 *   java -jar notificator.jar help
 */
public class CLI {

    public static void main(String[] args) {
        if (args.length == 0) {
            printHelp();
            System.exit(0);
        }

        String command = args[0].toLowerCase();

        switch (command) {
            case "send":
                handleSend(args);
                break;
            case "list":
                handleList();
                break;
            case "help":
            case "--help":
            case "-h":
                printHelp();
                break;
            case "version":
            case "--version":
            case "-v":
                printVersion();
                break;
            default:
                System.err.println("Unknown command: " + command);
                System.err.println("Run 'help' for usage information.");
                System.exit(1);
        }
    }

    private static void handleSend(String[] args) {
        if (args.length < 3) {
            System.err.println("Usage: send <provider> <message> [options]");
            System.err.println("Example: send telegram \"Hello World!\"");
            System.exit(1);
        }

        String provider = args[1].toLowerCase();
        String message = args[2];

        // Parse options
        Map<String, Object> params = new HashMap<>();
        params.put("message", message);

        for (int i = 3; i < args.length; i++) {
            if (args[i].startsWith("--")) {
                String key = args[i].substring(2);
                if (i + 1 < args.length && !args[i + 1].startsWith("--")) {
                    String value = args[i + 1];
                    params.put(key, value);
                    i++; // Skip next arg
                }
            }
        }

        // Validate provider
        if (!Notifier.hasProvider(provider)) {
            System.err.println("Error: Provider '" + provider + "' not found");
            System.err.println("Available providers: " + Notifier.listProviders());
            System.exit(1);
        }

        // Send notification
        try {
            NotificationResponse response = Notifier.notify(provider, params);

            if (response.isSuccess()) {
                System.out.println("✅ Notification sent successfully!");
                System.out.println("Provider: " + response.getProvider());
                System.out.println("Message ID: " + response.getMessageId());
                System.exit(0);
            } else {
                System.err.println("❌ Failed to send notification");
                System.err.println("Provider: " + response.getProvider());
                System.err.println("Error: " + response.getErrorMessage());
                System.exit(1);
            }
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void handleList() {
        System.out.println("Available providers:");
        System.out.println();

        var providers = Notifier.listProviders();
        if (providers.isEmpty()) {
            System.out.println("  (no providers registered)");
        } else {
            providers.forEach(provider -> {
                System.out.println("  • " + provider);
            });
        }

        System.out.println();
        System.out.println("Configure providers with environment variables:");
        System.out.println("  TELEGRAM_BOT_TOKEN, TELEGRAM_DEFAULT_CHAT_ID");
        System.out.println("  SLACK_WEBHOOK_URL");
        System.out.println("  (See documentation for details)");
    }

    private static void printHelp() {
        System.out.println("Notification Library CLI");
        System.out.println();
        System.out.println("USAGE:");
        System.out.println("  notificator <command> [arguments]");
        System.out.println();
        System.out.println("COMMANDS:");
        System.out.println("  send <provider> <message> [options]");
        System.out.println("      Send a notification");
        System.out.println();
        System.out.println("  list");
        System.out.println("      List available providers");
        System.out.println();
        System.out.println("  help");
        System.out.println("      Show this help message");
        System.out.println();
        System.out.println("  version");
        System.out.println("      Show version information");
        System.out.println();
        System.out.println("EXAMPLES:");
        System.out.println("  # Send Telegram notification");
        System.out.println("  notificator send telegram \"Deploy completed! ✅\"");
        System.out.println();
        System.out.println("  # Send Email");
        System.out.println("  notificator send email \"Hello World\" \\");
        System.out.println("    --to user@example.com \\");
        System.out.println("    --from noreply@example.com \\");
        System.out.println("    --subject \"Test Email\"");
        System.out.println();
        System.out.println("  # Send Slack notification");
        System.out.println("  notificator send slack \"Build passed\" \\");
        System.out.println("    --webhook_url https://hooks.slack.com/...");
        System.out.println();
        System.out.println("  # List providers");
        System.out.println("  notificator list");
        System.out.println();
        System.out.println("ENVIRONMENT VARIABLES:");
        System.out.println("  TELEGRAM_BOT_TOKEN          Telegram bot token");
        System.out.println("  TELEGRAM_DEFAULT_CHAT_ID    Default Telegram chat ID");
        System.out.println("  SLACK_WEBHOOK_URL           Slack webhook URL");
        System.out.println();
        System.out.println("For more information, visit:");
        System.out.println("  https://github.com/yourorg/notification-lib");
    }

    private static void printVersion() {
        System.out.println("Notification Library v1.0.0-SNAPSHOT");
        System.out.println("Java " + System.getProperty("java.version"));
    }
}