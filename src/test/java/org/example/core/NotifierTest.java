package org.example.core;

import org.example.core.notification.Notification;
import org.example.core.notification.provider.NotificationProvider;
import org.example.core.notification.response.NotificationResponse;
import org.example.core.notification.response.NotificationResponseImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Notifier (facade/registry).
 * Tests provider registration, lookup, and the notify convenience method.
 */
class NotifierTest {

    @BeforeEach
    void setUp() {
        // Clear providers before each test (if Notifier had a clear method)
        // For now, we work with the statically registered providers
    }

    @Test
    void listProviders_shouldIncludeSlack() {
        // When
        Set<String> providers = Notifier.listProviders();

        // Then
        assertTrue(providers.contains("slack"));
    }

    @Test
    void hasProvider_withRegisteredProvider_shouldReturnTrue() {
        // Then
        assertTrue(Notifier.hasProvider("slack"));
        assertTrue(Notifier.hasProvider("SLACK")); // Case-insensitive
    }

    @Test
    void hasProvider_withUnregisteredProvider_shouldReturnFalse() {
        // Then
        assertFalse(Notifier.hasProvider("nonexistent"));
    }

    @Test
    void get_withRegisteredProvider_shouldReturnProvider() {
        // When
        NotificationProvider<?> provider = Notifier.get("slack");

        // Then
        assertNotNull(provider);
        assertEquals("slack", provider.getName());
    }

    @Test
    void get_caseInsensitive_shouldWork() {
        // When
        NotificationProvider<?> provider1 = Notifier.get("slack");
        NotificationProvider<?> provider2 = Notifier.get("SLACK");
        NotificationProvider<?> provider3 = Notifier.get("Slack");

        // Then
        assertNotNull(provider1);
        assertNotNull(provider2);
        assertNotNull(provider3);
        assertEquals(provider1.getName(), provider2.getName());
    }

    @Test
    void get_withUnregisteredProvider_shouldThrowException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Notifier.get("nonexistent")
        );

        assertTrue(exception.getMessage().contains("not found"));
        assertTrue(exception.getMessage().contains("nonexistent"));
    }

    @Test
    void register_withNewProvider_shouldSucceed() {
        // Given
        MockNotificationProvider mockProvider = new MockNotificationProvider("mock");

        // When
        Notifier.register(mockProvider);

        // Then
        assertTrue(Notifier.hasProvider("mock"));
        assertEquals(mockProvider, Notifier.get("mock"));
    }

    @Test
    void register_withDuplicateName_shouldThrowException() {
        // Given
        MockNotificationProvider mock1 = new MockNotificationProvider("duplicate");
        MockNotificationProvider mock2 = new MockNotificationProvider("duplicate");

        // When
        Notifier.register(mock1);

        // Then
        assertThrows(IllegalArgumentException.class, () ->
                Notifier.register(mock2)
        );
    }

    @Test
    void notify_withValidParams_shouldWork() {
        // Given
        MockNotificationProvider mockProvider = new MockNotificationProvider("test-provider");
        Notifier.register(mockProvider);

        Map<String, Object> params = Map.of(
                "message", "Test message",
                "key1", "value1"
        );

        // When
        NotificationResponse response = Notifier.notify("test-provider", params);

        // Then
        assertTrue(response.isSuccess());
        assertEquals(1, mockProvider.getSendCallCount());
    }

    @Test
    void notify_shouldCreateNotificationFromParams() {
        // Given
        MockNotificationProvider mockProvider = new MockNotificationProvider("test2");
        Notifier.register(mockProvider);

        // When
        Notifier.notify("test2", Map.of(
                "message", "Hello",
                "extra", "data"
        ));

        // Then
        Notification lastNotification = mockProvider.getLastNotification();
        assertNotNull(lastNotification);
        assertEquals("Hello", lastNotification.getMessage());
        assertEquals("data", lastNotification.getMetadataAsString("extra"));
    }

    @Test
    void notify_withInvalidProvider_shouldThrowException() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
                Notifier.notify("nonexistent", Map.of("message", "Test"))
        );
    }

    @Test
    void notify_withInvalidParams_shouldThrowException() {
        // Given - params without "message"
        Map<String, Object> params = Map.of("key", "value");

        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
                Notifier.notify("slack", params)
        );
    }

    /**
     * Mock provider for testing.
     */
    static class MockNotificationProvider implements NotificationProvider<Notification> {
        private final String name;
        private int sendCallCount = 0;
        private Notification lastNotification;

        public MockNotificationProvider(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public NotificationResponse send(Notification notification) {
            sendCallCount++;
            lastNotification = notification;
            return NotificationResponseImpl.success(name, "mock-id-" + sendCallCount);
        }

        public int getSendCallCount() {
            return sendCallCount;
        }

        public Notification getLastNotification() {
            return lastNotification;
        }
    }
}