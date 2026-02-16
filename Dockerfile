# Stage 1: Build
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN apk add --no-cache maven && \
    mvn clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/target/notificationslib-*.jar app.jar
ENV TELEGRAM_BOT_TOKEN="CHANGE_ME"
ENV TELEGRAM_DEFAULT_CHAT_ID="CHANGE_ME"

# Create a convenience script 'notify' so you can just type 'notify send ...'
RUN echo '#!/bin/sh' > /usr/bin/notify && \
    echo 'java -jar /app/app.jar "$@"' >> /usr/bin/notify && \
    chmod +x /usr/bin/notify

# Default to a shell.
# Run with: docker run -it <image_name>
CMD ["/bin/sh"]
