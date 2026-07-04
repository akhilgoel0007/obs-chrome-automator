package com.obs;

import com.obs.utils.Console;
import com.obs.utils.Wait;

import static com.obs.annotation.DelayValues.DELAY_AFTER_COMPLETING_ONE_TOPIC_RECORDING;
import static com.obs.annotation.DelayValues.DELAY_AFTER_RESETTING_VIDEO;
import static com.obs.utils.Constants.VIDEO_PLAYBACK_SPEED;

public class PwTopicVideoHandler extends PwVideoPlayerPageHandler {
    public PwTopicVideoHandler(PwPageHandler pwPageHandler) {
        super(pwPageHandler);
    }

    public void exitBackToTopicsPage() {
        if (!super.videoIsPaused()) {
            super.toggleVideo(VideoPlayerActions.PAUSE);
        }

        super.toggleFullScreen();
        Console.success("Player screen minimized.", 2,0,0);

        super.goBackToTopicsPage();
        Wait.forSeconds(DELAY_AFTER_COMPLETING_ONE_TOPIC_RECORDING);
    }
}
