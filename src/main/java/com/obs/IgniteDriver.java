package com.obs;

import com.obs.annotation.DelayedExecutor;
import com.obs.machine.ChromeDriver;
import com.obs.studio.OBSManager;
import com.obs.utils.Console;

import java.util.concurrent.atomic.AtomicBoolean;

import static com.obs.utils.Constants.VIDEOS_TO_RECORD;

public class IgniteDriver implements Runnable {
    public final OBSManager obsManager;
    private final AtomicBoolean internetIsAvailable;
    private final AtomicBoolean allTopicsAreRecorded;

    private boolean chromeDriverIsRunning = false;

    public IgniteDriver(
            OBSManager obsManager,
            AtomicBoolean internetIsAvailable,
            AtomicBoolean allTopicsAreRecorded
    ) {
        this.obsManager = obsManager;
        this.internetIsAvailable = internetIsAvailable;
        this.allTopicsAreRecorded = allTopicsAreRecorded;
    }

    // The function triggered when state changes to true
    private void startIgniteDriver() {
        Console.info("\n   *** [Process A] Start() triggered! Resuming tasks. ***\n");
    }

    // The function triggered when state changes to false
    private void stopIgniteDriver() {
        Console.info("\n   *** [Process A] Stop() triggered! Pausing all tasks. ***\n");
    }

    private boolean initializedChromeDriver() {
        try {
            ChromeDriver chromeDriver = new ChromeDriver();
            chromeDriver.initialize();

            return true;
        } catch (RuntimeException exception) {
            Console.error("Failed to start Chrome: " + exception.getMessage(), 1, 0, 0);
            return false;
        }
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            if (!this.chromeDriverIsRunning) {
                /* Start new chrome instance... */
                this.chromeDriverIsRunning = this.initializedChromeDriver();
            }

            if (this.chromeDriverIsRunning) {
                PwPageHandler pwPageHandler = new PwPageHandler();
                PwHomePageHandler pwHomePageHandler = new PwHomePageHandler(pwPageHandler);
                PwDashboardHandler pwDashboardHandler = new PwDashboardHandler(
                        obsManager, pwPageHandler, VIDEOS_TO_RECORD
                );

                // Initiate PW page handler execution...
                DelayedExecutor.execute(pwPageHandler, "initiatePage");

                // Initiate PW Homepage loading...
                pwHomePageHandler.initiateProcess();

                // Initiate Navigation to PW Dashboard Page...
                pwDashboardHandler.navigateToUnit();

                // Initiate Navigation Recording of Topics in Unit...
                pwDashboardHandler.initiateRecordingOfTopicsInUnit(
                        internetIsAvailable, allTopicsAreRecorded
                );
            }
        }
    }
}
