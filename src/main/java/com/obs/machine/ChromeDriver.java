package com.obs.machine;

import com.obs.utils.Console;
import com.obs.utils.Wait;

import java.io.IOException;

import static com.obs.annotation.DelayValues.*;

public class ChromeDriver {
    public void killAllChromeProcesses() throws RuntimeException {
        try {
            Console.step("Killing all existing Chrome processes");
            ProcessBuilder processBuilder = new ProcessBuilder(
                    "taskkill", "/F", "/IM", "chrome.exe"
            );

            Process process = processBuilder.start();
            process.waitFor();

            Console.success("Chrome processes terminated.", 1, 0, 0);

            Wait.forSeconds(POST_KILL_CHROME_PROCESS_WAIT);
            Console.info(
                    String.format("Execution halted for %d seconds.",
                            POST_KILL_CHROME_PROCESS_WAIT
                    ), 1, 0, 0
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to kill Chrome processes: " + e.getMessage());
        }
    }

    public void startChrome() throws RuntimeException {
        String chromePath = "C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe";

        try {
            Console.step("Starting Chrome", 0, 1, 0);
            ProcessBuilder processBuilder = new ProcessBuilder(
                    chromePath,
                    "--remote-debugging-port=9222",
                    "--disable-notifications",
                    "--user-data-dir=C:\\ChromeDebug",
                    "--disable-gesture-requirement-for-presentation"
            );

            processBuilder.start();
            Console.success("Chrome started successfully.", 1, 0, 0);

            Wait.forSeconds(POST_CHROME_PROCESS_START_WAIT);
            Console.info(
                    String.format("Execution halted for %d seconds: Waiting for Chrome to become ready.",
                            POST_CHROME_PROCESS_START_WAIT
                    ), 1, 0, 0
            );
        } catch (IOException e) {
            throw new RuntimeException("Failed to start Chrome: " + e.getMessage());
        }
    }

    public void initialize() throws RuntimeException {
        Console.header("Chrome Initialization Started");
        killAllChromeProcesses();
        startChrome();

        Console.success("Chrome initialized successfully.", 0, 1, 0);
    }
}
