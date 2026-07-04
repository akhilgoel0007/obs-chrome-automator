package com.obs;

import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.util.concurrent.atomic.AtomicBoolean;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.obs.utils.Console;
import com.obs.utils.Wait;

import static com.obs.annotation.DelayValues.DELAY_AFTER_FULL_SCREEN_TOGGLE;
import static com.obs.utils.Constants.VIDEO_PLAYBACK_SPEED;

public class PwVideoPlayerPageHandler {
    protected final PwPageHandler pwPageHandler;
    private final String videoSelector = "#vjs_video_3_html5_api";

    public enum VideoPlayerActions {
        PLAY, PAUSE
    }

    public PwVideoPlayerPageHandler(PwPageHandler pwPageHandler) {
        this.pwPageHandler = pwPageHandler;
    }

    public void waitForVideoMetaDataToLoad() {
        pwPageHandler.getBrowserPage()
                .waitForFunction(
                        "selector => {" +
                                "  const v = document.querySelector(selector);" +
                                "  return v && v.readyState >= 1;" +
                                "}",
                        videoSelector
                );
    }

    /**
     * Resets the video by setting its current time back to 0.
     */
    public void resetVideo() {
        pwPageHandler.getBrowserPage()
                .locator(videoSelector)
                .evaluate("v => v.currentTime = 0");

        pwPageHandler.waitForDocumentLoad(1, 0 , 0);
    }

    /** Plays the video if it is currently paused. */
    public void toggleVideo(VideoPlayerActions action) {
        Locator toggleVideoButton = pwPageHandler.getBrowserPage()
                .locator("#play-pause-action");

        toggleVideoButton.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE));

        if (action == VideoPlayerActions.PLAY) {
            if (videoIsPaused()) {
                toggleVideoButton.click();
            }
        } else if (action == VideoPlayerActions.PAUSE) {
            if (!videoIsPaused()) {
                toggleVideoButton.click();
            }
        } else {
            toggleVideoButton.click();
        }
    }

    public boolean videoIsPaused() {
        // Locate the video element and evaluate its 'paused' property
        return (Boolean) pwPageHandler.getBrowserPage()
                .locator(videoSelector)
                .evaluate("v => v.paused");
    }

    public boolean videoIsBuffering() {
        if (!videoIsPaused()) {
            double time1 = this.getVideoCurrentDurationInSeconds()
                    .doubleValue();

            // Wait a short duration
            Wait.forSeconds(1);

            double time2 = this.getVideoCurrentDurationInSeconds()
                    .doubleValue();

            int readyState = ((Number) pwPageHandler.getBrowserPage()
                    .locator(videoSelector)
                    .evaluate("v => v.readyState"))
                    .intValue();

            // currentTime didn't advance and browser doesn't have enough data
            return Math.abs(time2 - time1) < 0.25 && readyState < 3;
        } else {
            return false;
        }
    }

    public Number getVideoCurrentDurationInSeconds() {
        return (Number) pwPageHandler.getBrowserPage()
                .locator(videoSelector)
                .evaluate("v => v.currentTime");
    }

    public int getVideoDurationInSeconds() {
        Number totalDuration = (Number) pwPageHandler.getBrowserPage()
                .locator(videoSelector)
                .evaluate("v => v.duration");

        return totalDuration.intValue();
    }

    public int getVideoDurationWithPlaybackSpeed(int videoDuration) {
        return (int) Math.ceil(videoDuration / VIDEO_PLAYBACK_SPEED);
    }

    public boolean videoIsComplete(int topicDurationInSecs) {
        double currentVideoDuration = this.getVideoCurrentDurationInSeconds()
                .doubleValue();

        double durationGap = Math.abs(topicDurationInSecs - currentVideoDuration);

        Console.info(
                String.format("Total Video Duration: %d", topicDurationInSecs),
                2, 0, 0
        );

        Console.info(
                String.format("Current Video Duration: %2f", currentVideoDuration),
                2, 0, 0
        );

        Console.info(
                String.format("Gap between times: %2f", durationGap),
                2, 0, 0
        );

        return durationGap < 5;
    }

    /**
     * Changes the playback rate of the video to a custom speed (e.g., 1.5f, 2.0f).
     */
    public void playVideoAtFastPace(double videoSpeed) {
        pwPageHandler.getBrowserPage()
                .locator(videoSelector)
                .evaluate("(v, speed) => v.playbackRate = speed", videoSpeed);
    }

    public void toggleFullScreen() {
        try {
            Robot robot = new Robot();
            robot.keyPress(KeyEvent.VK_F11);
            robot.keyRelease(KeyEvent.VK_F11);

            Wait.forSeconds(DELAY_AFTER_FULL_SCREEN_TOGGLE);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public void goBackToTopicsPage() {
        pwPageHandler.getBrowserPage().goBack();
        pwPageHandler.waitForDocumentLoad(1, 0 , 0);
    }
}
