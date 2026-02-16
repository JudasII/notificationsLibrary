# 🐳 Docker Usage Guide

Complete guide for using the Notification Library with Docker.

---

## 🏗️ Building the Image

### Build from source:
```bash
# Build the JAR first
mvn clean package -DskipTests

# Build Docker image
docker build -t notificator .
```

**Image size:** ~180MB (JRE Alpine + JAR)

---

## 🚀 Basic Usage

### Help
```bash
docker run --rm notificator help
```

### List Available Providers
```bash
docker run --rm notificator list
```

### Version
```bash
docker run --rm notificator version
```

---

## 📨 Sending Notifications

### Telegram

**With environment variables (recommended):**
```bash
docker run --rm \
  -e TELEGRAM_BOT_TOKEN="your_token" \
  -e TELEGRAM_DEFAULT_CHAT_ID="your_chat_id" \
  notificator send telegram "Hello from Docker! 🐳"
```

**Without default chat_id:**
```bash
docker run --rm \
  -e TELEGRAM_BOT_TOKEN="your_token" \
  notificator send telegram "Hello!" --chat_id "123456789"
```

**With Markdown:**
```bash
docker run --rm \
  -e TELEGRAM_BOT_TOKEN="your_token" \
  -e TELEGRAM_DEFAULT_CHAT_ID="your_chat_id" \
  notificator send telegram "*Bold* _Italic_ \`Code\`" --parse_mode Markdown
```

---

### Email (Simulated)

```bash
docker run --rm notificator send email "Hello World" \
  --to user@example.com \
  --from noreply@example.com \
  --subject "Test Email"
```

**With CC:**
```bash
docker run --rm notificator send email "Meeting tomorrow" \
  --to user@example.com \
  --from boss@example.com \
  --subject "Reminder" \
  --cc manager@example.com
```

---

### Slack (Simulated)

```bash
docker run --rm notificator send slack "Build completed! ✅" \
  --webhook_url https://hooks.slack.com/services/YOUR/WEBHOOK/URL
```

**With custom settings:**
```bash
docker run --rm notificator send slack "Deploy to production" \
  --webhook_url https://hooks.slack.com/... \
  --username "Deploy Bot" \
  --icon_emoji ":rocket:" \
  --channel "#deployments"
```

---

## 🔧 Real-World Examples

### CI/CD Pipeline (GitHub Actions)

```yaml
name: Notify on Deploy

on:
  push:
    branches: [main]

jobs:
  deploy:
    runs-on: ubuntu-latest
    steps:
      - name: Deploy
        run: ./deploy.sh
        
      - name: Notify Telegram
        run: |
          docker run --rm \
            -e TELEGRAM_BOT_TOKEN="${{ secrets.TELEGRAM_BOT_TOKEN }}" \
            -e TELEGRAM_DEFAULT_CHAT_ID="${{ secrets.TELEGRAM_CHAT_ID }}" \
            notificator send telegram "✅ Deploy to production completed!"
```

---

### Cron Job (Daily Report)

```bash
# /etc/crontab
0 9 * * * docker run --rm \
  -e TELEGRAM_BOT_TOKEN="$TELEGRAM_BOT_TOKEN" \
  -e TELEGRAM_DEFAULT_CHAT_ID="$TELEGRAM_CHAT_ID" \
  notificator send telegram "📊 Daily report is ready!"
```

---

### Backup Script

```bash
#!/bin/bash
# backup.sh

echo "Starting backup..."
./run_backup.sh

if [ $? -eq 0 ]; then
  docker run --rm \
    -e TELEGRAM_BOT_TOKEN="$TELEGRAM_BOT_TOKEN" \
    -e TELEGRAM_DEFAULT_CHAT_ID="$TELEGRAM_CHAT_ID" \
    notificator send telegram "✅ Backup completed successfully"
else
  docker run --rm \
    -e TELEGRAM_BOT_TOKEN="$TELEGRAM_BOT_TOKEN" \
    -e TELEGRAM_DEFAULT_CHAT_ID="$TELEGRAM_CHAT_ID" \
    notificator send telegram "❌ Backup failed!"
fi
```

---

### Monitoring Alert

```bash
#!/bin/bash
# monitor.sh

CPU_USAGE=$(top -bn1 | grep "Cpu(s)" | awk '{print $2}' | cut -d'%' -f1)

if (( $(echo "$CPU_USAGE > 80" | bc -l) )); then
  docker run --rm \
    -e TELEGRAM_BOT_TOKEN="$TELEGRAM_BOT_TOKEN" \
    -e TELEGRAM_DEFAULT_CHAT_ID="$TELEGRAM_CHAT_ID" \
    notificator send telegram "⚠️ High CPU usage: ${CPU_USAGE}%"
fi
```

---

## 🌐 Docker Compose

**docker-compose.yml:**
```yaml
version: '3.8'

services:
  notificator:
    image: notificator:latest
    environment:
      - TELEGRAM_BOT_TOKEN=${TELEGRAM_BOT_TOKEN}
      - TELEGRAM_DEFAULT_CHAT_ID=${TELEGRAM_CHAT_ID}
    command: send telegram "Service started"
```

**Usage:**
```bash
# Create .env file
echo "TELEGRAM_BOT_TOKEN=your_token" > .env
echo "TELEGRAM_DEFAULT_CHAT_ID=your_chat_id" >> .env

# Run
docker-compose up
```

---

## 📦 Environment Variables

| Variable | Required | Description |
|----------|----------|-------------|
| `TELEGRAM_BOT_TOKEN` | For Telegram | Bot token from @BotFather |
| `TELEGRAM_DEFAULT_CHAT_ID` | Optional | Default chat ID for Telegram |
| `SLACK_WEBHOOK_URL` | For Slack | Webhook URL from Slack |

---

## 🔍 Troubleshooting

### "Provider not found"
```bash
# Check available providers
docker run --rm notificator list

# Make sure environment variables are set
docker run --rm \
  -e TELEGRAM_BOT_TOKEN="..." \
  notificator list
```

### "Failed to send notification"
```bash
# Check the error message
docker run --rm \
  -e TELEGRAM_BOT_TOKEN="..." \
  -e TELEGRAM_DEFAULT_CHAT_ID="..." \
  notificator send telegram "test"

# Verify environment variables inside container
docker run --rm \
  -e TELEGRAM_BOT_TOKEN="..." \
  --entrypoint /bin/sh \
  notificator -c "echo $TELEGRAM_BOT_TOKEN"
```

### "chat not found" (Telegram)
- Make sure you sent at least one message to your bot first
- Verify your chat_id is correct

---

## 🚢 Publishing Image

### Docker Hub
```bash
# Tag
docker tag notificator:latest yourusername/notificator:1.0.0
docker tag notificator:latest yourusername/notificator:latest

# Push
docker push yourusername/notificator:1.0.0
docker push yourusername/notificator:latest
```

### GitHub Container Registry
```bash
# Login
echo $GITHUB_TOKEN | docker login ghcr.io -u USERNAME --password-stdin

# Tag
docker tag notificator:latest ghcr.io/username/notificator:1.0.0

# Push
docker push ghcr.io/username/notificator:1.0.0
```

---

## 📊 Image Details

```bash
# View size
docker images notificator

# Inspect
docker inspect notificator

# View layers
docker history notificator
```

**Typical size:** ~180MB (Alpine + JRE 21 + JAR)

---

## 🎯 Quick Reference

```bash
# Help
docker run --rm notificator help

# List providers
docker run --rm notificator list

# Telegram
docker run --rm -e TELEGRAM_BOT_TOKEN="..." -e TELEGRAM_DEFAULT_CHAT_ID="..." \
  notificator send telegram "message"

# Email
docker run --rm notificator send email "message" \
  --to user@example.com --from noreply@example.com --subject "Hi"

# Slack
docker run --rm notificator send slack "message" \
  --webhook_url https://hooks.slack.com/...
```

---

## 💡 Tips

1. **Store secrets securely:**
    - Use Docker secrets in Swarm
    - Use Kubernetes secrets
    - Use CI/CD secret management

2. **Alias for convenience:**
   ```bash
   alias notify='docker run --rm -e TELEGRAM_BOT_TOKEN=$TELEGRAM_BOT_TOKEN -e TELEGRAM_DEFAULT_CHAT_ID=$TELEGRAM_CHAT_ID notificator send telegram'
   
   # Now you can:
   notify "Deploy completed!"
   ```

3. **Use in scripts:**
   ```bash
   NOTIFIER="docker run --rm -e TELEGRAM_BOT_TOKEN=$TELEGRAM_BOT_TOKEN notificator"
   $NOTIFIER send telegram "Script started"
   ./your-script.sh
   $NOTIFIER send telegram "Script completed"
   ```

---

**For more information, see [README.md](README.md)**