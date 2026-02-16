# 🔮 Future Plans & Architecture Decisions

This document explains key architectural decisions and outlines the evolution roadmap for the Notification Library.

---

## 🏗️ Architectural Decisions

### Why a Facade?

**Decision:** Use `Notifier` as a single entry point for all providers.

**Rationale:**
- **Simplicity:** One place to access all notification functionality
- **Discoverability:** `Notifier.notify()` is intuitive and self-documenting
- **Backward Compatibility:** Changes to providers don't affect client code
- **Inspired by Python's notifiers:** `notify('slack', ...)` pattern

**Benefits:**
```java
// Simple, clean API
Notifier.notify("telegram", params);

// vs alternative (no facade)
TelegramProvider provider = new TelegramProvider(config);
provider.initialize();
provider.send(notification);
```

**Trade-offs:**
- ✅ Easy to use
- ✅ Hides complexity
- ⚠️ Slightly less flexible than direct provider access
- ⚠️ Static registry (but can be instance-based if needed)

---

### Why NOT Spring?

**Decision:** Build as a pure Java library, not a Spring application.

**Rationale:**

**1. Framework Agnostic = Maximum Versatility**
```java
// Works in ANY Java environment
- Plain Java applications
- Spring Boot
- Quarkus
- Micronaut
- Android (with modifications)
- Standalone scripts
```

**2. Lightweight**
- **This library:** ~500KB + 2 dependencies (Gson, SLF4J)
- **With Spring:** ~30MB + dozens of dependencies

**3. No Framework Lock-in**
```java
// User chooses their framework
@SpringBootApplication
public class MyApp {
    public void sendNotification() {
        Notifier.notify("telegram", params); // Just works
    }
}
```

**4. Easier Testing**
```java
// No Spring context needed
MockProvider mock = new MockProvider();
Notifier.register(mock);
// Test immediately
```

**Trade-offs:**
- ✅ Universal compatibility
- ✅ Minimal footprint
- ✅ No framework coupling
- ⚠️ Manual dependency injection
- ⚠️ No autoconfiguration magic
- ⚠️ User handles bean lifecycle (if needed)

**Future:** Can create optional `notification-spring-boot-starter` module without forcing it on all users.

---

### Why Library-First Instead of Service?

**Decision:** Build as an embedded library, not a standalone REST service.

**Rationale:**

**1. Embedded = No Network Latency**
```java
// Library (embedded)
response = Notifier.notify("telegram", params); // Microseconds

// Service (network call)
response = httpClient.post("http://notification-service/send", params); // Milliseconds
```

**2. User Controls Everything**
- Deployment strategy
- Scaling approach
- Configuration management
- Error handling
- Authentication

**3. Easier Testing**
```java
// Library: Direct testing
@Test
void testNotification() {
    var response = Notifier.notify("mock", params);
    assertTrue(response.isSuccess());
}

// Service: Need HTTP mocking or test containers
```

**4. Lower Operational Complexity**
```
Library:
- Add dependency
- Configure
- Use

Service:
- Deploy service
- Configure networking
- Handle service discovery
- Monitor uptime
- Manage versions
- Handle authentication
```

**Trade-offs:**
- ✅ Zero latency
- ✅ Simpler architecture
- ✅ User controls deployment
- ⚠️ Each app bundles the library (but it's tiny)
- ⚠️ No centralized notification management
- ⚠️ Each app manages its own config

**Future Option:** Build REST API wrapper for users who want centralized service:
```java
// notification-service (separate module)
@RestController
public class NotificationController {
    @PostMapping("/notify")
    public NotificationResponse send(@RequestBody NotificationRequest req) {
        return Notifier.notify(req.getProvider(), req.getParams());
    }
}
```

---

## 🛠️ How to Add a New Provider

Complete step-by-step guide for adding a new notification provider.

### Step 1: Create Provider Package

```
src/main/java/org/example/providers/sms/
├── SmsNotification.java         # Type-safe notification
├── SmsProvider.java             # Provider implementation
└── TwilioApiClient.java         # API client
```

### Step 2: Implement Type-Safe Notification (Optional but Recommended)

```java
package org.example.providers.sms;

import org.example.core.notification.Notification;

public class SmsNotification implements Notification {
    private final String message;
    private final String phoneNumber;
    private final String senderId;
    
    // Constructor, getters, builder...
    
    @Override
    public String getMessage() {
        return message;
    }
    
    @Override
    public Map<String, Object> getMetadata() {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("phone_number", phoneNumber);
        metadata.put("sender_id", senderId);
        return metadata;
    }
}
```

### Step 3: Implement Provider

```java
package org.example.providers.sms;

import org.example.core.notification.provider.NotificationProvider;

public class SmsProvider implements NotificationProvider<Notification> {
    private static final String PROVIDER_NAME = "sms";
    private final TwilioApiClient apiClient;
    
    public SmsProvider() {
        String accountSid = System.getenv("TWILIO_ACCOUNT_SID");
        String authToken = System.getenv("TWILIO_AUTH_TOKEN");
        this.apiClient = new TwilioApiClient(accountSid, authToken);
    }
    
    @Override
    public String getName() {
        return PROVIDER_NAME;
    }
    
    @Override
    public NotificationResponse send(Notification notification) {
        // 1. Validate
        String phoneNumber = notification.getMetadataAsString("phone_number");
        if (phoneNumber == null) {
            return NotificationResponseImpl.failure(PROVIDER_NAME, "Missing phone_number");
        }
        
        // 2. Send
        TwilioResponse response = apiClient.sendSms(phoneNumber, notification.getMessage());
        
        // 3. Handle response
        if (response.isSuccess()) {
            return NotificationResponseImpl.success(PROVIDER_NAME, response.getSid());
        } else {
            return NotificationResponseImpl.failure(PROVIDER_NAME, response.getError());
        }
    }
}
```

### Step 4: Implement API Client

```java
package org.example.providers.sms;

public class TwilioApiClient {
    private final String accountSid;
    private final String authToken;
    private final HttpClient httpClient;
    
    public TwilioResponse sendSms(String to, String message) {
        // HTTP POST to Twilio API
        // Parse response
        // Return TwilioResponse
    }
}
```

### Step 5: Register Provider

```java
// In Notifier.java static block
static {
    register(new SlackProvider());
    register(new EmailProvider());
    register(new TelegramProvider());
    register(new SmsProvider());  // ← Add here
}
```

### Step 6: Write Tests

```java
class SmsProviderTest {
    @Test
    void send_withValidNumber_shouldSucceed() {
        MockTwilioClient mockClient = new MockTwilioClient();
        mockClient.setNextResponse(TwilioResponse.success("SM123"));
        
        SmsProvider provider = new SmsProvider(mockClient);
        Notification notification = NotificationImpl.builder()
            .message("Test SMS")
            .addMetadata("phone_number", "+1234567890")
            .build();
        
        NotificationResponse response = provider.send(notification);
        
        assertTrue(response.isSuccess());
    }
}
```

### Step 7: Document

Update `README.md`:
```markdown
| **SMS** | ✅ Production | Real HTTP | Twilio API |
```

---

## 🚀 Evolution Roadmap

### Phase 1: Core Improvements (Next)

#### **Async Support**
```java
CompletableFuture<NotificationResponse> future = 
    Notifiers.notifyAsync("telegram", params);

future.thenAccept(response -> {
    if (response.isSuccess()) {
        log.info("Notification sent: {}", response.getMessageId());
    }
});

// Or batch
List<CompletableFuture<NotificationResponse>> futures = 
    notifications.stream()
        .map(n -> Notifiers.notifyAsync(n.getProvider(), n.getParams()))
        .collect(Collectors.toList());

CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
```

**Benefits:**
- Non-blocking operations
- Better resource utilization
- Parallel batch sending

**Implementation complexity:** Medium (~8-10k LOC)

---

#### **Retry Strategies**
```java
RetryPolicy policy = RetryPolicy.builder()
    .maxAttempts(3)
    .backoff(ExponentialBackoff.builder()
        .initialDelay(Duration.ofSeconds(1))
        .multiplier(2.0)
        .maxDelay(Duration.ofSeconds(30))
        .build())
    .retryOn(NetworkException.class, TimeoutException.class)
    .build();

NotificationResponse response = Notifiers.notify("telegram", params, policy);
```

**Benefits:**
- Handle transient failures
- Exponential backoff prevents API hammering
- Configurable per-provider

**Implementation complexity:** Medium (~6-8k LOC)

---

### Phase 2: Advanced Features

#### **Rate Limiting**
```java
RateLimiter limiter = RateLimiter.builder()
    .perSecond(10)     // Max 10 messages/second
    .perMinute(100)    // Max 100 messages/minute
    .perHour(1000)     // Max 1000 messages/hour
    .build();

TelegramProvider provider = new TelegramProvider()
    .withRateLimiter(limiter);
```

**Benefits:**
- Respect API rate limits
- Prevent account suspension
- Cost control for paid APIs

**Implementation complexity:** Medium (~5-7k LOC)

---

#### **Circuit Breaker**
```java
CircuitBreakerConfig config = CircuitBreakerConfig.builder()
    .failureThreshold(5)              // Open after 5 failures
    .timeout(Duration.ofSeconds(60))  // Keep open for 60s
    .halfOpenAttempts(3)              // Try 3 times when half-open
    .build();

provider.withCircuitBreaker(config);
```

**When to implement:**
- High-volume production use
- Cost-sensitive APIs (SMS, push)
- Need to fail fast

**Benefits:**
- Prevent cascading failures
- Reduce load on failing services
- Faster failure detection

**Implementation complexity:** Medium (~6-8k LOC)

---

#### **Message Templating**
```java
Template template = Template.builder()
    .message("Hello {{name}}, your verification code is {{code}}")
    .build();

Notification notification = template.render(Map.of(
    "name", "John",
    "code", "123456"
));

Notifiers.notify("sms", notification);
// Result: "Hello John, your verification code is 123456"
```

**Benefits:**
- Consistent messaging
- Localization support
- Variable substitution

**Implementation complexity:** Low-Medium (~4-6k LOC)

---

#### **Pluggable Serialization**
```java
// Default JSON
Serializer jsonSerializer = new GsonSerializer();

// Protocol Buffers for efficiency
Serializer protobufSerializer = new ProtobufSerializer();

// Custom
Serializer customSerializer = new CustomSerializer();

provider.withSerializer(protobufSerializer);
```

**Use case:**
- Binary protocols (gRPC, Protobuf)
- XML-based APIs
- Custom formats

**Implementation complexity:** Medium (~5-7k LOC)

---

### Phase 3: Enterprise Features

#### **Dependency Injection Integration**
```java
// Spring Boot Starter (optional module)
@EnableNotifications
@SpringBootApplication
public class MyApplication {
    // Auto-configured NotificationService bean available
}

@Service
public class UserService {
    @Autowired
    private NotificationService notifier;
    
    public void sendWelcome(User user) {
        notifier.notify("email", Map.of(
            "to", user.getEmail(),
            "template", "welcome"
        ));
    }
}
```

**Benefits:**
- Spring-native experience
- Autoconfiguration
- Property-based config

**Trade-off:**
- Optional module (doesn't affect core library)
- Users who don't want Spring aren't forced to use it

**Implementation complexity:** Medium (~8-10k LOC for starter)

---

#### **Observability**
```java
// Metrics
MetricsCollector metrics = new PrometheusMetrics();
provider.withMetrics(metrics);

// Metrics exposed:
// - notification_sent_total{provider="telegram", status="success"}
// - notification_duration_seconds{provider="telegram"}
// - notification_errors_total{provider="telegram", error_type="timeout"}

// Tracing (OpenTelemetry)
TracingConfig tracing = TracingConfig.builder()
    .serviceName("notification-library")
    .endpoint("http://jaeger:14268/api/traces")
    .build();

provider.withTracing(tracing);
```

**Benefits:**
- Production debugging
- Performance monitoring
- SLA tracking

**Implementation complexity:** High (~10-15k LOC)

---

#### **Multi-Tenancy**
```java
// Different configs per tenant
NotificationService tenant1Service = Notifiers.forTenant("tenant1")
    .withProvider("telegram", tenant1TelegramConfig)
    .build();

NotificationService tenant2Service = Notifiers.forTenant("tenant2")
    .withProvider("telegram", tenant2TelegramConfig)
    .build();
```

**Use case:**
- SaaS applications
- Isolated customer configurations

**Implementation complexity:** High (~12-15k LOC)

---

## 📈 Priority Ranking

**Immediate (Next 1-2 months):**
1. Retry Strategies ⭐⭐⭐
2. Async Support ⭐⭐⭐

**Short-term (3-6 months):**
3. Rate Limiting ⭐⭐
4. Message Templating ⭐⭐
5. Circuit Breaker ⭐

**Long-term (6-12 months):**
6. Dependency Injection (Spring Starter) ⭐⭐
7. Observability ⭐⭐
8. Pluggable Serialization ⭐

**As Needed:**
9. Multi-Tenancy (if SaaS use case)

---

## 🤝 Contributing

Want to implement one of these features?

1. Open an issue discussing the approach
2. Reference this document in your design
3. Keep the library philosophy: simple, clean, extensible
4. Add comprehensive tests
5. Update documentation

---

**This is a living document. As requirements evolve, priorities may shift.**