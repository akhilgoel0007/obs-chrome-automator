package com.obs;

import com.microsoft.playwright.Locator;
import com.obs.annotation.DelayedExecutor;
import com.obs.annotation.DelayedMethod;
import com.obs.record.VideosToRecord;
import com.obs.studio.OBSManager;
import com.obs.utils.Console;
import com.obs.utils.Wait;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.obs.annotation.DelayValues.*;
import static com.obs.utils.Constants.VIDEO_COMPLETE_THRESHOLD_CHECK;
import static com.obs.utils.Constants.VIDEO_PLAYBACK_SPEED;

public class PwDashboardHandler extends PwTopicVideoHandler {
    private final OBSManager obsManager;
    private final PwPageHandler pwPageHandler;
    private final VideosToRecord videosToRecord;

    public PwDashboardHandler(
            OBSManager obsManager, PwPageHandler pwPageHandler, VideosToRecord videosToRecord
    ) {
        super(pwPageHandler);

        this.obsManager = obsManager;
        this.pwPageHandler = pwPageHandler;
        this.videosToRecord = videosToRecord;
    }

    public String normalizeTxt(String textToNormalize) {
        return String.join("_", textToNormalize.split("\\s+"))
                .toLowerCase();
    }

    public Locator pageListElement(Locator elements, String targetEleName) {
        Integer subjectIdx = null;

        for (int i = 0; i < elements.count(); i++) {
            Locator element = elements.nth(i);
            String pwSubjectTileTitle = normalizeTxt(element.innerText());

            if (pwSubjectTileTitle.contains(targetEleName.toLowerCase())) {
                subjectIdx = i;
                break;
            }
        }

        if (subjectIdx != null) {
            return elements.nth(subjectIdx);
        }

        return null;
    }

    @DelayedMethod(secs = DELAY_BEFORE_CLICKING_ALL_CLASSES_BUTTON)
    public void clickAllClasses() {
        Console.step("Checking for \"All Classes\" Button.", 0, 1, 0);
        Locator allClasses = pwPageHandler.getBrowserPage()
                .getByText("All Classes");

        if (allClasses.count() > 0) {
            Console.success("Clicking for \"All Classes\" Button.", 1, 0, 0);
            allClasses.click();

            pwPageHandler.waitForDocumentLoad(1, 0, 0);
        }
    }

    @DelayedMethod(secs = DELAY_BEFORE_CLICKING_SUBJECT_BUTTON)
    public void selectSubject() {
        Console.step("Checking for \"" + videosToRecord.subject() + "\".", 0, 1, 0);
        Locator elements = pwPageHandler.getBrowserPage()
                .locator("div[id^='subject-card-']");

        Locator targetEle = pageListElement(
                elements, normalizeTxt(videosToRecord.subject())
        );

        if (targetEle != null) {
            Console.success("Clicking for \"" + videosToRecord.subject() + "\" Button.", 1, 0, 0);
            targetEle.click();

            pwPageHandler.waitForDocumentLoad(1, 0, 0);
        }
    }

    @DelayedMethod(secs = DELAY_BEFORE_CLICKING_UNIT_BUTTON)
    public void selectUnit() {
        Console.step("Checking for \"" + videosToRecord.unit() + "\".", 0, 1, 0);
        Locator elements = pwPageHandler.getBrowserPage()
                .locator("div[id^='unit-card-']");

        Locator targetEle = pageListElement(
                elements, normalizeTxt(videosToRecord.unit())
        );

        if (targetEle != null) {
            Console.success("Clicking for \"" + videosToRecord.unit() + "\" Button.", 1, 0, 0);
            targetEle.click();

            pwPageHandler.waitForDocumentLoad(1, 0, 0);
        }
    }

    @DelayedMethod(secs = DELAY_BEFORE_CLICKING_TOPIC_BUTTON)
    public void selectTopic(String topic) {
        Console.step("Checking for \"" + topic + "\".", 0, 1, 0);
        Locator elements = pwPageHandler.getBrowserPage()
                .locator("div[id^='lecture-card-']");

        Locator targetEle = pageListElement(elements, normalizeTxt(topic));

        if (targetEle != null) {
            Console.success(
                    "Clicking for \"" + topic + "\" Button.",
                    1, 0, 0, true
            );

            targetEle.click();

            pwPageHandler.waitForDocumentLoad(1, 0, 0);
        }
    }

    public void navigateToUnit() {
        DelayedExecutor.execute(this, "clickAllClasses");
        DelayedExecutor.execute(this, "selectSubject");
        DelayedExecutor.execute(this, "selectUnit");
    }

    public void initiateRecordingOfTopicsInUnit(
            AtomicBoolean internetIsAvailable,
            AtomicBoolean allTopicsAreRecorded
    ) {
        List<String> topicsList = videosToRecord.topics();

        for (String topic : topicsList) {
            DelayedExecutor.execute(
                    this, "selectTopic", new Object[]{
                            topic
                    }
            );

            Console.info("Preparing video for recording.", 1, 1, 0, true);
            super.waitForVideoMetaDataToLoad();

            super.toggleVideo(VideoPlayerActions.PAUSE);

            super.resetVideo();
            Wait.forSeconds(DELAY_AFTER_RESETTING_VIDEO);
            Console.success("Video reset done.",2,0,0, true);

            int completeTopicDurationInSecs = super.getVideoDurationInSeconds();
            int topicDurationWithPlaybackSpeed = super.getVideoDurationWithPlaybackSpeed(
                    completeTopicDurationInSecs
            );

            Console.success(
                    String.format("Total video duration: [%d]", topicDurationWithPlaybackSpeed),
                    2,0,0, true
            );

            int currentVideoLoop = 0;
            int totalVideoLoops = Math.ceilDiv(topicDurationWithPlaybackSpeed, 5);
            int threshHoldLoops = (int) Math.ceil(totalVideoLoops * (VIDEO_COMPLETE_THRESHOLD_CHECK / 100));

            Console.success(
                    String.format("Total video loops: [%d]", totalVideoLoops),
                    2,0,0, true
            );

            super.toggleFullScreen();
            Console.success("Player entered into full screen mode.", 2,0,0, true);

            super.playVideoAtFastPace(VIDEO_PLAYBACK_SPEED);
            Console.success(
                    String.format("Increasing the playback speed to [%2fx].", VIDEO_PLAYBACK_SPEED),
                    2, 0,0, true
            );

            super.toggleVideo(VideoPlayerActions.PLAY);
            Console.success("Playing video.", 2, 0,0, true);

            while (currentVideoLoop < totalVideoLoops) {
                if (totalVideoLoops - currentVideoLoop < threshHoldLoops) {
                    boolean videoFinished = super.videoIsComplete(completeTopicDurationInSecs);

                    if (videoFinished) {
                        Console.success("Video recording is finished.", 2, 0,0, true);
                        break;
                    } else {
                        Console.info("Video recording finished status: " + videoFinished, 2, 0,0, true);
                    }
                }

                Wait.forSeconds(4); // 4 seconds

                boolean buffering = super.videoIsBuffering();  // 1s

                if (internetIsAvailable.get() && !buffering) {
                    if (super.videoIsPaused()) {
                        super.toggleVideo(VideoPlayerActions.PLAY);
                    }

                    if (obsManager.hasRecordingBegan()) {
                        if (obsManager.isPaused()) {
                            obsManager.startOrResumeRecording();
                        }
                    } else {
                        obsManager.startOrResumeRecording();
                    }

                    currentVideoLoop++;

                    Console.success(
                            String.format(
                                    "[Loop %d] Continue playing video.", currentVideoLoop
                            ), 2, 1, 0, true
                    );
                } else if (!internetIsAvailable.get() || buffering) {
                    if (buffering) {
                        Console.warn("Video is buffering!", 2, 0, 0, true);
                    }

                    if (!super.videoIsPaused()) {
                        super.toggleVideo(VideoPlayerActions.PAUSE);
                    }

                    if (!obsManager.isPaused()) {
                        obsManager.pauseRecording();
                    }

                    Console.warn(
                            String.format(
                                    "[Loop %d] Pause video.", (currentVideoLoop + 1)
                            ), 2, 1, 0, true
                    );
                }
            }

            if (!super.videoIsPaused()) {
                super.toggleVideo(VideoPlayerActions.PAUSE);
            }

            obsManager.stopRecording();
            obsManager.resetRecordingFlags();

            super.exitBackToTopicsPage();
        }

        allTopicsAreRecorded.set(true);
    }
}
