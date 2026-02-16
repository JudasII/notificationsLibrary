# Notification Library

A lightweight, framework-agnostic Java library for sending notifications across multiple channels with a unified API.

**Inspired by Python's [notifiers](https://github.com/liiight/notifiers).**

---

##  Features

-  **Unified API** - Same interface for all channels
-  *Multiple Providers** - Slack, Email, Telegram (real API)
-  **Type-Safe** - Compile-time validation with builder pattern
-  **Zero Dependencies** - No Spring, Quarkus, or frameworks required
-  **Well Tested** - 130+ unit and integration tests
- 📦**Lightweight** - ~500KB JAR

---

## 🚀 Quick Start


### Basic Usage

```java
import org.example.core.Notifier;
import java.util.Map;

// Send a notification
Notifier.notify("telegram", Map.of(
    "message", "Hello from Java! 🚀"
));
```

---

## 📋 Available Providers

| Provider | Status | Type | API |
|----------|--------|------|-----|
| **Telegram** | ✅ Production | Real HTTP | Bot API |
| **Slack** | ✅ Simulated | Webhooks | Incoming Webhooks |
| **Email** | ✅ Simulated | SMTP | Mail Server |

---

## 💡 Usage Examples

### Generic Approach 

```java
// Telegram
Notifier.notify("telegram", Map.of(
    "message", "Deployment successful! ✅"
));

// Email
Notifier.notify("email", Map.of(
    "message", "Welcome to our service!",
    "to", "user@example.com",
    "from", "noreply@example.com",
    "subject", "Welcome"
));

// Slack
Notifier.notify("slack", Map.of(
    "message", "Build completed",
    "webhook_url", "https://hooks.slack.com/..."
));
```

### Type-Safe Approach

```java
import org.example.providers.telegram.TelegramNotification;

TelegramNotification notification = TelegramNotification.builder()
    .message("*Important Alert*\nSystem is back online")
    .chatId("123456789")
    .markdown()  // Enable Markdown formatting
    .build();

Notifier.get("telegram").send(notification);
```

---

## ⚙️ Configuration

### Telegram Setup

1. **Create bot with [@BotFather](https://t.me/botfather):**
   ```
   /newbot
   ```

2. **Get your chat ID:**
    - Send a message to your bot
    - Visit: `https://api.telegram.org/bot<TOKEN>/getUpdates`
    - Copy the `chat_id`

3. **Set environment variables:**
   ```bash
   export TELEGRAM_BOT_TOKEN="your_token_here"
   export TELEGRAM_DEFAULT_CHAT_ID="your_chat_id"
   ```

4. **Run:**
   ```bash
   mvn clean package
   java -jar target/notification-lib-1.0.0-SNAPSHOT.jar
   ```

See [TELEGRAM_SETUP.md](TELEGRAM_SETUP.md) for detailed instructions.

### Slack Setup

```java
Notifier.notify("slack", Map.of(
    "message", "Hello Slack!",
    "webhook_url", System.getenv("SLACK_WEBHOOK_URL")
));
```

### Email Setup

```java
Notifier.notify("email", Map.of(
    "message", "Email body",
    "to", "user@example.com",
    "from", "noreply@example.com",
    "subject", "Subject"
));
```

---

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=SlackProviderTest

# With coverage
mvn clean verify
```

---

## 🐳 Docker

```bash
# Build image
docker build -t notificator .

# Send notification
docker run --rm \
  -e TELEGRAM_BOT_TOKEN="..." \
  -e TELEGRAM_DEFAULT_CHAT_ID="..." \
  notificator send telegram "Hello from Docker!"

# List providers
docker run --rm notificator list

# Help
docker run --rm notificator help
```

---

## 🔧 Adding a New Provider

1. **Implement the interface:**
   ```java
   public class SmsProvider implements NotificationProvider<Notification> {
       public String getName() { return "sms"; }
       public NotificationResponse send(Notification n) { ... }
   }
   ```

2. **Register:**
   ```java
   Notifier.register(new SmsProvider());
   ```

3. **Use:**
   ```java
   Notifier.notify("sms", params);
   ```

See [FUTURE_PLANS.md](FUTURE_PLANS.md) for detailed guide.

---

## 📚 Documentation

- [TELEGRAM_SETUP.md](TELEGRAM_SETUP.md) - Telegram integration guide
- [FUTURE_PLANS.md](FUTURE_PLANS.md) - Architecture decisions and roadmap

---

## 🏗️ Architecture

```
Client Code
    ↓
Notifier (Facade)
    ↓
NotificationProvider<T> (Interface)
    ↓
Provider Implementation (Slack, Email, Telegram)
    ↓
Client Layer (HTTP, SMTP, API)
```

**Design Patterns:** Strategy, Facade, Builder, Registry

**Principles:** SOLID, Interface-based design, Dependency Inversion

---


### Framework Agnostic
Works with Spring, Quarkus, plain Java, or any JVM framework.

### Type-Safe
```java
// Compile-time validation
TelegramNotification.builder()
    .message("test")
    .chatId("123")  // ← IDE autocomplete
    .build();       // ← Validates required fields
```

### Extensible
Add new providers without modifying existing code (Open/Closed Principle).

### Lightweight
No heavyweight dependencies. Just pure Java + Gson for JSON.

---

## 📊 Project Stats

- **Lines of Code:** ~2,500
- **Test Coverage:** 130+ tests
- **Dependencies:** 2 (Gson, SLF4J)
- **Java Version:** 21+
- **Build Tool:** Maven

---

## 🤝 Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open Pull Request

---

---

## 🙏 Acknowledgments

- Inspired by [notifiers](https://github.com/liiight/notifiers) (Python)
- Built following SOLID principles and clean architecture

---

**Made with ❤️ and Java 21**