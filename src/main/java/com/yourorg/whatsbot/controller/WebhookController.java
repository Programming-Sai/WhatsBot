package com.yourorg.whatsbot.controller;

import io.github.cdimascio.dotenv.Dotenv;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@RestController
public class WebhookController {

    private final Dotenv dotenv = Dotenv.load();
    private final String VERIFY_TOKEN = dotenv.get("WEBHOOK_VERIFY_TOKEN").trim();
    private final String WHAPI_TOKEN = dotenv.get("WHAPI_TOKEN").trim();
    private final String GROQ_API_KEY = dotenv.get("GROQ_API_KEY").trim();

    private final RestTemplate restTemplate = new RestTemplate();

    @GetMapping("/webhook")
    public ResponseEntity<String> verifyWebhook(
            @RequestParam(name = "hub.mode", required = false) String mode,
            @RequestParam(name = "hub.verify_token", required = false) String token,
            @RequestParam(name = "hub.challenge", required = false) String challenge) {

        if ("subscribe".equals(mode) && VERIFY_TOKEN.equals(token)) {
            return ResponseEntity.ok(challenge);
        }

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Verification failed");
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> receiveMessage(@RequestBody String payload) {
        System.out.println("Received payload: " + payload);

        try {
            JSONObject obj = new JSONObject(payload);
            JSONArray messages = obj.optJSONArray("messages");

            if (messages == null || messages.isEmpty()) {
                return ResponseEntity.ok("No messages");
            }

            for (int i = 0; i < messages.length(); i++) {
                JSONObject msg = messages.getJSONObject(i);

                if (msg.optBoolean("from_me", false)) {
                    continue;
                }

                String from = msg.optString("from", null);
                JSONObject textObj = msg.optJSONObject("text");
                if (from == null || textObj == null) {
                    continue;
                }

                String text = textObj.optString("body", "").trim();
                if (text.isEmpty()) {
                    continue;
                }

                System.out.println("Message from " + from + ": " + text);

                String aiResponse = getGroqResponse(text);
                sendWhapiMessage(from, aiResponse);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return ResponseEntity.ok("Message processed");
    }

    private String getGroqResponse(String prompt) {
        String groqUrl = "https://api.groq.com/openai/v1/chat/completions";

        JSONObject userMessage = new JSONObject();
        userMessage.put("role", "user");
        userMessage.put("content", prompt);

        JSONObject systemMessage = new JSONObject();
        systemMessage.put("role", "system");
        systemMessage.put("content",
                "You are a concise WhatsApp FAQ assistant for a company. " +
                "Answer clearly, briefly, and politely. If the question is unclear, ask one short follow-up question.");

        JSONArray messages = new JSONArray();
        messages.put(systemMessage);
        messages.put(userMessage);

        JSONObject body = new JSONObject();
        body.put("messages", messages);
        body.put("model", "openai/gpt-oss-120b");
        body.put("temperature", 1);
        body.put("max_completion_tokens", 8192);
        body.put("top_p", 1);
        body.put("stream", false);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(GROQ_API_KEY);

        HttpEntity<String> request = new HttpEntity<>(body.toString(), headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(groqUrl, request, String.class);
            String responseBody = response.getBody();

            if (responseBody == null || responseBody.isBlank()) {
                return "Sorry, I couldn't generate a response right now.";
            }

            JSONObject respJson = new JSONObject(responseBody);
            JSONArray choices = respJson.optJSONArray("choices");
            if (choices == null || choices.isEmpty()) {
                return "Sorry, I couldn't generate a response right now.";
            }

            JSONObject firstChoice = choices.getJSONObject(0);
            JSONObject message = firstChoice.optJSONObject("message");
            if (message == null) {
                return "Sorry, I couldn't generate a response right now.";
            }

            String content = message.optString("content", "").trim();
            if (content.isEmpty()) {
                return "Sorry, I couldn't generate a response right now.";
            }

            return content;

        } catch (Exception e) {
            e.printStackTrace();
            return "Sorry, I couldn't generate a response right now.";
        }
    }

    private void sendWhapiMessage(String to, String text) {
        String whapiUrl = "https://gate.whapi.cloud/messages/text";

        JSONObject body = new JSONObject();
        body.put("to", to);
        body.put("body", text);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(WHAPI_TOKEN);

        HttpEntity<String> request = new HttpEntity<>(body.toString(), headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(whapiUrl, request, String.class);
            System.out.println("Sent message to " + to + ": " + response.getStatusCode());
            System.out.println("Whapi response: " + response.getBody());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}