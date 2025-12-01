# WhatsBot

**WhatsBot** is a simple Java Spring Boot application that serves as a WhatsApp business bot for handling basic user inquiries. This is the initial setup with a running Spring Boot server, a placeholder endpoint, and environment configuration ready for WhatsApp API integration.

---

## Features (so far)

- Spring Boot project initialized with Gradle
- `HelloController` with a basic `/` endpoint
- Environment variables configured via `.env` for WhatsApp credentials
- Ready to integrate WhatsApp Business API
- Project structure prepared for controllers, resources, and tests

---

## Prerequisites

- Java 17+
- Gradle (wrapper included, no need to install globally)
- VS Code, IntelliJ, or any Java IDE
- WhatsApp Business API credentials (for future integration)

---

## Setup

1. Clone the repository:

```bash
git clone <repo-url>
cd WhatsBot
```

## Running WhatsBot

1. **Make sure Java 17+ is installed**.

2. **Set up environment variables**:

   Copy `.env.example` to `.env` and fill in your WhatsApp API credentials:

   ```env
   APP_SECRET=<YOUR_APP_SECRET>
   WHATSAPP_TOKEN=<YOUR_WHATSAPP_TOKEN>
   PHONE_NUMBER_ID=<YOUR_PHONE_NUMBER_ID>
   WEBHOOK_VERIFY_TOKEN=<YOUR_WEBHOOK_VERIFY_TOKEN>
   PORT=8080
   WHATSAPP_BUSINESS_ACCOUNT_ID=<YOUR_WHATSAPP_BUSINESS_ACCOUNT_ID>
   PHONE_NUMBER_ID=<YOUR_PHONE_NUMBER_ID>
   TEST_VARIABLE=ThisIsATestValue
   ```

3. **Build and refresh dependencies**:

   ```bash
   ./gradlew build
   ```

4. **Run the application**:

   ```bash
   ./gradlew bootRun
   ```

   - By default, the server runs on port `8080`.
   - You should see logs like:

   ```
   Tomcat started on port 8080
   Started WhatsbotApplication in 2.7 seconds
   ```

5. **Test the basic endpoint**:

   Open a browser or use curl:

   ```bash
   curl http://localhost:8080/
   ```

   You should see:

   ```
   WhatsBot is alive!
   ```
