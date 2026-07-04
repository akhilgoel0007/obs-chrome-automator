package com.obs.studio;

import com.obs.utils.Console;
import io.obswebsocket.community.client.OBSRemoteController;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static com.obs.utils.Constants.OBS_AUDIO_SRC_NAME;

public class OBSMuteCheck {
    public boolean audioSourceIsMuted(OBSRemoteController obsRemoteController) {
        // Create a CompletableFuture to hold our result once OBS replies
        CompletableFuture<Boolean> muteFuture = new CompletableFuture<>();

        obsRemoteController.getInputMute(OBS_AUDIO_SRC_NAME, response -> {
            if (response.isSuccessful()) {
                // Successfully got the status, fulfill the future
                muteFuture.complete(response.getInputMuted());

                if (response.getInputMuted()) {
                    Console.warn("The microphone '" + OBS_AUDIO_SRC_NAME + "' is muted.");
                } else {
                    Console.warn("The microphone '" + OBS_AUDIO_SRC_NAME + "' is listening.");
                }
            } else {
                muteFuture.complete(false);
                Console.error("Failed to get mute status: " + response);
            }
        });

        try {
            // Block and wait for the result, but add a timeout (e.g., 3 seconds)
            // so your application doesn't freeze forever if OBS drops the connection.
            return muteFuture.get(3, TimeUnit.SECONDS);
        } catch (Exception exception) {
            Console.error("Timeout or interrupted while waiting for OBS mute status.");
            exception.printStackTrace();
            return false; // Safe fallback if the request fails or times out
        }
    }

    public boolean unMuteAudioSource(OBSRemoteController obsRemoteController) {
        CompletableFuture<Boolean> unmuteFuture = new CompletableFuture<>();

        obsRemoteController.setInputMute(OBS_AUDIO_SRC_NAME, false, response -> {
            if (response.isSuccessful()) {
                Console.success("Successfully unmuted: " + OBS_AUDIO_SRC_NAME);
                unmuteFuture.complete(true);
            } else {
                Console.error("Failed to unmute: " + OBS_AUDIO_SRC_NAME + ". Ensure the source exists.");
                unmuteFuture.complete(false);
            }
        });

        try {
            return unmuteFuture.get(3, TimeUnit.SECONDS);
        } catch (Exception e) {
            Console.error("Timeout or interrupted while trying to unmute OBS.");
            e.printStackTrace();
            return false; // Safe fallback if the request fails or times out
        }
    }
}
