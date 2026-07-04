package com.obs.studio;

import com.obs.utils.Console;

public class OBSManager extends OBSRemoteControllerHandler {
    private boolean recordingBegan = false;
    private boolean recordingIsPaused = false;
    private boolean recordingIsInProgress = false;

    private final OBSMuteCheck obsMuteCheck;

    public OBSManager() {
        super();

        this.obsMuteCheck = new OBSMuteCheck();
    }

    public void startRecording() {
        if (super.isConnected()) {
            if (audioSourceIsMuted()) {
                unMuteAudioSource();
            }

            super.controller.startRecord(10);

            recordingBegan = true;
            recordingIsPaused = false;
            recordingIsInProgress = true;

            Console.debug("Recording started.", 2, 0, 0, true);
        }
    }

    public void pauseRecording() {
        if (super.isConnected()) {
            super.controller.pauseRecord(10);

            recordingIsPaused = true;
            recordingIsInProgress = false;

            Console.debug("Recording paused.", 2, 0, 0, true);
        }
    }

    public void startOrResumeRecording() {
        if (super.isConnected()) {
            if (recordingBegan) {
                super.controller.resumeRecord(10);

                recordingIsPaused = false;
                recordingIsInProgress = true;

                Console.debug("Recording resumed.", 2, 0, 0, true);
            } else {
                this.startRecording();
            }
        }
    }

    public void stopRecording() {
        if (super.isConnected()) {
            super.controller.stopRecord(10);

            recordingBegan = false;
            recordingIsPaused = false;
            recordingIsInProgress = false;

            Console.debug("Recording stopped.", 2, 0, 0, true);
        }
    }

    public void resetRecordingFlags() {
        recordingBegan = false;
        recordingIsPaused = false;
        recordingIsInProgress = false;
    }

    public boolean audioSourceIsMuted() {
        return obsMuteCheck.audioSourceIsMuted(super.getController());
    }

    public void unMuteAudioSource() {
        obsMuteCheck.unMuteAudioSource(super.getController());
    }

    public Boolean hasRecordingBegan() {
        return recordingBegan;
    }

    public boolean isRecording() {
        return recordingIsInProgress;
    }

    public boolean isPaused() {
        return recordingIsPaused;
    }
}
