package com.obs.utils;

import picocli.CommandLine.Help.Ansi;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

public final class Console {
    private static final String LOG_START = "@|";
    private static final String LOG_END = "|@";

    private static final Path LOG_DIR = Paths.get("logs");
    private static final BufferedWriter LOG_WRITER;

    static {
        try {
            Files.createDirectories(LOG_DIR);

            String fileName = "app-" +
                    LocalDateTime.now().format(
                            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")
                    ) + ".log";

            LOG_WRITER = Files.newBufferedWriter(
                    LOG_DIR.resolve(fileName),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            throw new RuntimeException("Unable to initialize log file.", e);
        }

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                LOG_WRITER.close();
            } catch (IOException ignored) {
            }

            /* Shut down Telegram threads gracefully */
            TelegramLogger.shutdown();
        }));
    }

    private Console() {
    }

    public enum LogLevel {
        INFO("[+]", "blue"),
        DEBUG("[$]", "magenta"),
        STEP("[>]", "white"),
        WARN("[!]", "yellow"),
        ERROR("[✗]", "red"),
        SUCCESS("[✓]", "green");

        private final String prefix;
        private final String color;

        LogLevel(String prefix, String color) {
            this.prefix = prefix;
            this.color = color;
        }

        public String prefix() {
            return prefix;
        }

        public String color() {
            return color;
        }
    }

    /* Single Parameter Overloads (Default: sendToTelegram = false) */

    public static void info(String message) {
        info(message, false);
    }

    public static void success(String message) {
        success(message, false);
    }

    public static void warn(String message) {
        warn(message, false);
    }

    public static void error(String message) {
        error(message, false);
    }

    public static void step(String message) {
        step(message, false);
    }

    public static void debug(String message) {
        debug(message, false);
    }

    public static void info(String message, boolean sendToTelegram) {
        info(message, 0, 0, 0, sendToTelegram);
    }

    public static void success(String message, boolean sendToTelegram) {
        success(message, 0, 0, 0, sendToTelegram);
    }

    public static void warn(String message, boolean sendToTelegram) {
        warn(message, 0, 0, 0, sendToTelegram);
    }

    public static void error(String message, boolean sendToTelegram) {
        error(message, 0, 0, 0, sendToTelegram);
    }

    public static void step(String message, boolean sendToTelegram) {
        step(message, 0, 0, 0, sendToTelegram);
    }

    public static void debug(String message, boolean sendToTelegram) {
        debug(message, 0, 0, 0, sendToTelegram);
    }

    public static void info(String message, int tabs, int preNewLine, int postNewLine) {
        info(message, tabs, preNewLine, postNewLine, false);
    }

    public static void success(String message, int tabs, int preNewLine, int postNewLine) {
        success(message, tabs, preNewLine, postNewLine, false);
    }

    public static void warn(String message, int tabs, int preNewLine, int postNewLine) {
        warn(message, tabs, preNewLine, postNewLine, false);
    }

    public static void error(String message, int tabs, int preNewLine, int postNewLine) {
        error(message, tabs, preNewLine, postNewLine, false);
    }

    public static void step(String message, int tabs, int preNewLine, int postNewLine) {
        step(message, tabs, preNewLine, postNewLine, false);
    }

    public static void debug(String message, int tabs, int preNewLine, int postNewLine) {
        debug(message, tabs, preNewLine, postNewLine, false);
    }

    public static void info(String message, int tabs, int preNewLine, int postNewLine, boolean sendToTelegram) {
        println(logMessage(LogLevel.INFO, message, tabs, preNewLine, postNewLine), sendToTelegram);
    }

    public static void success(String message, int tabs, int preNewLine, int postNewLine, boolean sendToTelegram) {
        println(logMessage(LogLevel.SUCCESS, message, tabs, preNewLine, postNewLine), sendToTelegram);
    }

    public static void warn(String message, int tabs, int preNewLine, int postNewLine, boolean sendToTelegram) {
        println(logMessage(LogLevel.WARN, message, tabs, preNewLine, postNewLine), sendToTelegram);
    }

    public static void error(String message, int tabs, int preNewLine, int postNewLine, boolean sendToTelegram) {
        println(logMessage(LogLevel.ERROR, message, tabs, preNewLine, postNewLine), sendToTelegram);
    }

    public static void step(String message, int tabs, int preNewLine, int postNewLine, boolean sendToTelegram) {
        println(logMessage(LogLevel.STEP, message, tabs, preNewLine, postNewLine), sendToTelegram);
    }

    public static void debug(String message, int tabs, int preNewLine, int postNewLine, boolean sendToTelegram) {
        println(logMessage(LogLevel.DEBUG, message, tabs, preNewLine, postNewLine), sendToTelegram);
    }

    public static void header(String title) {
        println("");
        println("@|cyan ========================================|@");
        println("@|cyan " + title + "|@");
        println("@|cyan ========================================|@");
        println("");
        println("");
    }

    public static void separator() {
        println("@|cyan ----------------------------------------|@");
    }

    private static String timestamp() {
        return LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("[d MMMM - HH:mm:ss]", Locale.ENGLISH));
    }

    public static String logMessage(
            LogLevel level, String message,
            int tabs, int preNewLine, int postNewLine
    ) {
        StringBuilder consoleLog = new StringBuilder();
        consoleLog.append(LOG_START).append(level.color()).append(" ");

        consoleLog.repeat("\n", Math.max(0, preNewLine));
        consoleLog.repeat("    ", Math.max(0, tabs));

        consoleLog
                .append("[").append(timestamp()).append("]")
                .append(level.prefix())
                .append(" ").append(message);

        consoleLog.repeat("\n", Math.max(0, postNewLine));
        consoleLog.append(LOG_END);

        return consoleLog.toString();
    }

    public static void println(String message) {
        println(message, false);
    }

    public static void println(String message, boolean sendToTelegram) {
        /* Print log to console (with colors). */
        System.out.println(Ansi.ON.string(message));

        /* Strip the ANSI tags for clean storage and transmission */
        String cleanMessage = stripAnsiTags(message);

        /* Write clean log to file */
        writeToFile(stripAnsiTags(message));

        /* Forward clean log to Telegram asynchronously only if explicitly requested */
        if (sendToTelegram) {
            String level = deduceLogLevel(message);
            TelegramLogger.log(level, cleanMessage);
        }
    }

    private static synchronized void writeToFile(String message) {
        try {
            LOG_WRITER.write(message);
            LOG_WRITER.newLine();
            LOG_WRITER.flush();
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }

    /**
     * Removes @|color ...|@ markup before writing to file.
     */
    private static String stripAnsiTags(String message) {
        if (!message.startsWith(LOG_START)) {
            return message;
        }

        int firstSpace = message.indexOf(' ');
        if (firstSpace == -1) {
            return message;
        }

        String body = message.substring(firstSpace + 1);

        if (body.endsWith(LOG_END)) {
            body = body.substring(0, body.length() - 2);
        }

        return body;
    }

    /**
     * Inspects the raw ANSI string to figure out what log level was used.
     */
    private static String deduceLogLevel(String message) {
        for (LogLevel level : LogLevel.values()) {
            /* Check if the message contains the color keyword assigned to the level */
            if (message.startsWith(LOG_START + level.color())) {
                return level.name();
            }
        }

        return "LOG"; // Fallback for headers/separators
    }
}
