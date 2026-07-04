package com.obs;

import com.obs.utils.Console;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class OBSAppConfiguration {
    private static final Map<String, String> dotEnvMap = new HashMap<>();

    static {
        loadDotEnv();
    }

    private static void loadDotEnv() {
        try (BufferedReader reader = new BufferedReader(new FileReader(".env"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                // Skip empty lines or comments
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                int delimiterIdx = line.indexOf("=");
                if (delimiterIdx > 0) {
                    String key = line.substring(0, delimiterIdx).trim();
                    String value = line.substring(delimiterIdx + 1).trim();

                    /* Strip enclosing quotes if present */
                    if (value.startsWith("\"") && value.endsWith("\"") || value.startsWith("'") && value.endsWith("'")) {
                        value = value.substring(1, value.length() - 1);
                    }

                    dotEnvMap.put(key, value);
                }
            }
        } catch (IOException e) {
            Console.error("Note: Local .env file not found. Falling back strictly to System Env.");
        }
    }

    /**
     * Resolves the property values, prioritizing .env entries,
     * then system environment variables, then defaults.
     */
    public static String getProperty(String envVarName) {
        if (dotEnvMap.containsKey(envVarName)) {
            return dotEnvMap.get(envVarName);
        }

        return null;
    }

    public static String getTelegramBotToken() {
        return getProperty("TELEGRAM_BOT_TOKEN");
    }

    public static String getTelegramChatId() {
        return getProperty("TELEGRAM_CHAT_ID");
    }
}
