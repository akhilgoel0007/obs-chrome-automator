package com.obs;

import com.obs.machine.NetworkDriver;
import com.obs.studio.OBSManager;
import com.obs.utils.Console;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

class Main {
    /**
     * 1. Check if Internet is up and running. If not -> exit.
     * 2. Check if OBS studio is up and running. If not -> exit.
     * 3. Try to spun up chrome process. If exception -> exit.
     * 4. Check if OBS studio is unmuted for Audio Output source -> make it active.
     * 5. Then start with the navigating process...
     * */
    public static void main(String[] args) {
        AtomicBoolean internetIsAvailable = new AtomicBoolean(true);
        AtomicBoolean allTopicsAreRecorded = new AtomicBoolean(false);
        AtomicReference<ScheduledFuture<?>> futureRef = new AtomicReference<>();

        NetworkDriver networkDriver = new NetworkDriver();

        if (networkDriver.internetIsAvailable()) {
            OBSManager obsManager = new OBSManager();
            Console.info("Machine driver process started.");

            if (obsManager.isOBSRunning()) {
                obsManager.connect();

                if (obsManager.isConnected()) {
                    if (obsManager.audioSourceIsMuted()) {
                        obsManager.unMuteAudioSource();
                    }

                    IgniteDriver driver = new IgniteDriver(
                            obsManager, internetIsAvailable, allTopicsAreRecorded
                    );

                    Thread igniteDriverThread = new Thread(driver);
                    igniteDriverThread.start();

                    // Create a Scheduler to handle the infinite toggling - A thread pool of 1 is enough since we only have one scheduling task
                    ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

                    // Define the task that the scheduler will run
                    Runnable toggleTask = () -> {
                        internetIsAvailable.set(networkDriver.internetIsAvailable());

                        Console.info(
                                String.format("Internet is %s", internetIsAvailable.get() ? "available": "NOT available")
                        );

                        if (allTopicsAreRecorded.get()) {
                            // Stop the scheduler once All the topics are recorded!
                            Console.success("All topics recorded: Stopping the Schedular.");
                            futureRef.get().cancel(false);
                        }
                    };

                    Console.info("[MAIN] Starting the 5-second infinite toggle scheduler...\n");

                    // Schedule and immediately store the returned future in our atomic wrapper
                    futureRef.set(scheduler.scheduleAtFixedRate(toggleTask, 0, 5, TimeUnit.SECONDS));
                }
            } else {
                Console.error("Unable to connect to OBS Studio via Websocket.! Terminating process.", 0, 0, 1);
            }
        } else {
            Console.error("No Internet Connectivity.! Terminating process.", 0, 0, 1);
            System.exit(0); // Normal & successful termination.
        }
    }
}
