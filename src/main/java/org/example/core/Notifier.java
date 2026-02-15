package org.example.core;

import org.example.core.notification.Notification;
import org.example.core.notification.NotificationImpl;
import org.example.core.notification.provider.NotificationProvider;
import org.example.core.notification.response.NotificationResponse;
import org.example.providers.email.EmailProvider;
import org.example.providers.slack.SlackProvider;
import org.example.providers.telegram.TelegramProvider;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Main facade for the notification library.
 * Inspired by Python's notifiers:
 * - get_notifier('slack') → Notifier.get("slack")
 * - notify('slack', params) → Notifier.notify("slack", params)
 * Design Patterns:
 * - Facade: Provides simple API hiding complex provider management
 * - Registry: Maintains map of available providers
 * - Factory: Creates/retrieves providers by name
 * Usage:
 *
 *   // Option 1: Direct notify (Python style)
 *   Notifier.notify("email", Map.of(
 *       "message", "Hello!",
 *       "to", "user@example.com",
 *       "from", "noreply@example.com",
 *       "subject", "Welcome"
 *   ));
 *   // Option 2: Get provider first
 *   NotificationProvider<?> email = Notifier.get("email");
 *   email.send(notification);
 */
public class Notifier {

    private static final Map<String, NotificationProvider<?>> providers = new HashMap<>();

    // Static initialization - register built-in providers
    static {
        register(new SlackProvider());
        register(new EmailProvider());

        // Register Telegram if configured
        try {
            register(new TelegramProvider());
        } catch (IllegalStateException e) {
            // TELEGRAM_BOT_TOKEN not set - skip registration
            // This is OK for development without Telegram
        }

        // Future providers will be registered here:
        // register(new SmsProvider());
        // register(new PushProvider());
    }

    /**
     * Registers a notification provider.
     *
     * This allows:
     * 1. Built-in providers to auto-register (static block)
     * 2. Users to add custom providers
     *
     * @param provider the provider to register
     * @throws IllegalArgumentException if provider with same name already exists
     */
    public static void register(NotificationProvider<?> provider) {
        String name = provider.getName().toLowerCase();
        if (providers.containsKey(name)) {
            throw new IllegalArgumentException(
                    "Provider already registered: " + name);
        }
        providers.put(name, provider);
    }

    /**
     * Gets a registered provider by name.
     *
     * Python equivalent: get_notifier('slack')
     *
     * @param name provider name (case-insensitive)
     * @return the provider instance
     * @throws IllegalArgumentException if provider not found
     */
    public static NotificationProvider<?> get(String name) {
        NotificationProvider<?> provider = providers.get(name.toLowerCase());
        if (provider == null) {
            throw new IllegalArgumentException(
                    "Provider not found: '" + name + "'. Available: " + listProviders());
        }
        return provider;
    }

    /**
     * Sends a notification using the specified provider.
     *
     * Python equivalent: notify('slack', message='Hi', webhook_url='...')
     *
     * This is a convenience method that:
     * 1. Creates a NotificationImpl from params
     * 2. Gets the provider
     * 3. Sends the notification
     *
     * @param providerName name of the provider to use
     * @param params notification parameters (must include "message")
     * @return response indicating success/failure
     */
    @SuppressWarnings("unchecked")
    public static NotificationResponse notify(String providerName, Map<String, Object> params) {
        // Build notification from params
        NotificationImpl notification = NotificationImpl.from(params);

        // Get provider and send (with type erasure)
        NotificationProvider<Notification> provider =
                (NotificationProvider<Notification>) get(providerName);
        return provider.send(notification);
    }

    /**
     * Lists all registered provider names.
     *
     * @return set of provider names
     */
    public static Set<String> listProviders() {
        return providers.keySet();
    }

    /**
     * Checks if a provider is registered.
     *
     * @param name provider name (case-insensitive)
     * @return true if provider exists
     */
    public static boolean hasProvider(String name) {
        return providers.containsKey(name.toLowerCase());
    }

    // Private constructor to prevent instantiation
    private Notifier() {
        throw new UnsupportedOperationException("This is a utility class");
    }
}