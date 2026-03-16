# WhatsBot

A Spring Boot WhatsApp bot backend that receives incoming messages via webhook, generates AI-powered responses using the Groq API, and sends replies back through the Whapi messaging platform.

---

## About

WhatsBot is built for businesses that want an automated WhatsApp presence. It connects to WhatsApp via a webhook, processes inbound messages, queries Groq's LLM for a concise FAQ-style response, and delivers it back to the sender — all handled in a single Spring Boot application.

---

## Tech Stack

|                 |                                            |
| --------------- | ------------------------------------------ |
| Language        | Java                                       |
| Framework       | Spring Boot                                |
| Build Tool      | Gradle                                     |
| HTTP Client     | RestTemplate                               |
| AI              | Groq API (`openai/gpt-oss-120b`)           |
| WhatsApp        | Whapi (`gate.whapi.cloud`)                 |
| Config          | Dotenv (`io.github.cdimascio:dotenv-java`) |
| Payload Parsing | `org.json`                                 |

---

## Project Structure

```
WhatsBot/
├── src/
│   └── main/
│       └── java/
│           └── com/yourorg/whatsbot/
│               ├── controller/
│               │   ├── WebhookController.java   # Core bot logic — webhook + Groq + Whapi
│               │   └── HelloController.java     # Health check endpoint
│               └── WhatsbotApplication.java     # Entry point
├── .env                                         # Local secrets (not committed)
├── .env.example                                 # Template for env vars
├── build.gradle
├── gradlew
└── settings.gradle
```

---

## Environment Variables

Create a `.env` file in the project root (copy from `.env.example`):

```env
WEBHOOK_VERIFY_TOKEN=your_webhook_verify_token
WHAPI_TOKEN=your_whapi_api_token
GROQ_API_KEY=your_groq_api_key
```

| Variable               | Description                                              |
| ---------------------- | -------------------------------------------------------- |
| `WEBHOOK_VERIFY_TOKEN` | Token used to verify the webhook handshake with WhatsApp |
| `WHAPI_TOKEN`          | Bearer token for sending messages via Whapi              |
| `GROQ_API_KEY`         | API key for Groq chat completions                        |

---

## Installation

**Prerequisites:** Java 17+, a [Whapi](https://whapi.cloud) account, a [Groq](https://console.groq.com) API key

```bash
# 1. Clone the repository
git clone https://github.com/Programming-Sai/WhatsBot.git
cd WhatsBot

# 2. Set up environment variables
cp .env.example .env
# Fill in your credentials in .env

# 3. Build
./gradlew build
```

---

## Running

```bash
./gradlew bootRun
```

Server starts on `http://localhost:8080`.

To expose it publicly for webhook registration, use a tunnelling tool:

```bash
ngrok http 8080
```

Register your webhook URL with Whapi/WhatsApp:

```
https://<your-ngrok-url>/webhook
```

---

## Endpoints

### `GET /webhook` — Webhook Verification

Called by WhatsApp when you register the webhook URL.

```
GET /webhook?hub.mode=subscribe&hub.verify_token=your_token&hub.challenge=12345
```

Returns the `hub.challenge` value if the token matches. Returns `403` otherwise.

---

### `POST /webhook` — Incoming Messages

WhatsApp POSTs inbound messages here. The bot:

1. Parses the payload and skips any `from_me` messages
2. Extracts the sender and message text
3. Sends the text to Groq for an AI response
4. Delivers the reply to the sender via Whapi

**Sample inbound payload:**

```json
{
  "messages": [
    {
      "from": "233XXXXXXXXX",
      "from_me": false,
      "text": { "body": "What are your working hours?" }
    }
  ]
}
```

**Bot response delivered to sender via Whapi:**

```
Our working hours are Monday to Friday, 8am – 5pm GMT. Is there anything else I can help you with?
```

---

## Bot Behaviour

The system prompt instructs the model to act as a concise WhatsApp FAQ assistant:

- Answers clearly, briefly, and politely
- Asks one short follow-up question if the input is unclear
- Skips outbound (`from_me`) messages to avoid reply loops
- Falls back gracefully if Groq or Whapi calls fail

---

## Testing

```bash
# Simulate an incoming message locally
curl -X POST http://localhost:8080/webhook \
  -H "Content-Type: application/json" \
  -d '{
    "messages": [{
      "from": "233XXXXXXXXX",
      "from_me": false,
      "text": { "body": "Hello, what services do you offer?" }
    }]
  }'
```

---

## Notes

- All bot logic lives in `WebhookController.java` — Groq and Whapi calls are handled in private methods within the same class
- The Groq model is set to `openai/gpt-oss-120b` with `max_completion_tokens: 8192` — adjust in `getGroqResponse()` as needed
- `.env` is excluded from version control via `.gitignore`; never commit real credentials

---
