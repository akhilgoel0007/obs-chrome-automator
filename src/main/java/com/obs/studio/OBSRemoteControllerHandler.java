package com.obs.studio;

import com.obs.utils.Console;
import io.obswebsocket.community.client.OBSRemoteController;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.ConnectException;
import java.net.SocketTimeoutException;

import static com.obs.utils.Constants.*;

public class OBSRemoteControllerHandler {
    protected OBSRemoteController controller;

    /* Check If OBS is running */
    public boolean isOBSRunning() {
        int timeoutMilliseconds = 2000; // 2 seconds

        // 1. Create an unconnected socket
        try (Socket socket = new Socket()) {

            // 2. Attempt to connect with our strict timeout
            socket.connect(new InetSocketAddress(OBS_HOST, OBS_PORT), timeoutMilliseconds);
            return true;

        } catch (ConnectException e) {
            // OBS is definitely off, and the OS actively refused the connection
            Console.error("OBS is not running on port " + OBS_PORT + " (Connection refused).");
            return false;

        } catch (SocketTimeoutException e) {
            // OBS is off, and the attempt timed out after 2 seconds
            Console.error("Connection to OBS timed out. Assuming it is closed.");
            return false;

        } catch (Exception e) {
            // Catch-all for any other weird network errors (e.g., no internet, bad host IP)
            Console.error("Could not verify OBS status: " + e.getMessage());
            return false;
        }
    }

    /* Connect to OBS Studio */
    public void connect() {
        try {
            System.setProperty("org.slf4j.simpleLogger.log.io.obswebsocket.community", "error");

            controller = OBSRemoteController.builder()
                    .host(OBS_HOST)
                    .port(OBS_PORT)
                    .password(OBS_PASSWORD)
                    .connectionTimeout(3)
                    .build();

            controller.connect();

            Console.debug("Connected to OBS WebSocket.");
        } catch (Exception e) {
            throw new RuntimeException("Failed to connect to OBS", e);
        }
    }

    public boolean isConnected() {
        return controller != null;
    }

    public OBSRemoteController getController() {
        return this.controller;
    }
}
