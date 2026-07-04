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

    public static void info(String message) {
        info(message, 0, 0 ,0);
    }

    public static void success(String message) {
        success(message, 0, 0 ,0);
    }

    public static void warn(String message) {
        warn(message, 0, 0 ,0);
    }

    public static void error(String message) {
        error(message, 0, 0 ,0);
    }

    public static void step(String message) {
        step(message, 0, 0 ,0);
    }

    public static void debug(String message) {
        debug(message, 0, 0 ,0);
    }

    public static void info(String message, int tabs, int preNewLine, int postNewLine) {
        println(logMessage(LogLevel.INFO, message, tabs, preNewLine, postNewLine));
    }

    public static void success(String message, int tabs, int preNewLine, int postNewLine) {
        println(logMessage(LogLevel.SUCCESS, message, tabs, preNewLine, postNewLine));
    }

    public static void warn(String message, int tabs, int preNewLine, int postNewLine) {
        println(logMessage(LogLevel.WARN, message, tabs, preNewLine, postNewLine));
    }

    public static void error(String message, int tabs, int preNewLine, int postNewLine) {
        println(logMessage(LogLevel.ERROR, message, tabs, preNewLine, postNewLine));
    }

    public static void step(String message, int tabs, int preNewLine, int postNewLine) {
        println(logMessage(LogLevel.STEP, message, tabs, preNewLine, postNewLine));
    }

    public static void debug(String message, int tabs, int preNewLine, int postNewLine) {
        println(logMessage(LogLevel.DEBUG, message, tabs, preNewLine, postNewLine));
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
        // Print log to console.
        System.out.println(Ansi.ON.string(message));

        // Write log to file.
        writeToFile(stripAnsiTags(message));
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
}
