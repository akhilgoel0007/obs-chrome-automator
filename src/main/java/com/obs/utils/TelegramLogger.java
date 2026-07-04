package com.obs.utils;

import com.obs.OBSAppConfiguration;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TelegramLogger {
    private static final ExecutorService executor = Executors.newFixedThreadPool(2);
    private static final HttpClient httpClient = HttpClient.newHttpClient();

    /**
     * Public method to send log messages asynchronously.
     * @param level The severity level (INFO, WARN, ERROR)
     * @param message The actual log message
     */
    public static void log(String level, String message) {
        // Fetch configurations via AppConfig
        String botToken = OBSAppConfiguration.getTelegramBotToken();
        String chatId = OBSAppConfiguration.getTelegramChatId();

        // Validation guardrail
        if (botToken == null || botToken.isEmpty() || chatId == null || chatId.isEmpty()) {
            Console.error("WARNING: Telegram Logger credentials missing from AppConfig. Log skipped.");
            return;
        }

        // Format the message with HTML formatting supported by Telegram
        String formattedMessage = String.format("<b>[%s]</b> %s", level.toUpperCase(), message);

        // Dispatches the HTTP request to the background thread pool
        executor.submit(() -> sendToTelegram(botToken, chatId, formattedMessage));
    }

    private static void sendToTelegram(String botToken, String chatId, String text) {
        try {
            String urlParameters = String.format("chat_id=%s&text=%s&parse_mode=HTML",
                    URLEncoder.encode(chatId, StandardCharsets.UTF_8),
                    URLEncoder.encode(text, StandardCharsets.UTF_8)
            );

            String urlStr = "https://api.telegram.org/bot" + botToken + "/sendMessage";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(urlStr))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(urlParameters))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                System.err.println("Telegram Log Failed. Status: " + response.statusCode() +
                        " | Response: " + response.body());
            }

        } catch (Exception e) {
            System.err.println("Error sending log to Telegram: " + e.getMessage());
        }
    }

    public static void shutdown() {
        executor.shutdown();
    }
}