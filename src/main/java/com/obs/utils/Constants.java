package com.obs.utils;

import com.obs.record.VideosToRecord;

import java.util.List;

public class Constants {
    public static final String NETWORK_CONNECTIVITY_CHECK = "http://clients3.google.com/generate_204";

    public static final double VIDEO_PLAYBACK_SPEED = 1.25;
    public static final double VIDEO_COMPLETE_THRESHOLD_CHECK = 3;

    public static final String OBS_HOST = "127.0.0.1";
    public static final int OBS_PORT = 4455;
    public static final String OBS_PASSWORD = "udCG8JP1hoCWMcEd";
    public static final String OBS_AUDIO_SRC_NAME = "PWRecorder";

    public static final VideosToRecord VIDEOS_TO_RECORD = new VideosToRecord(
            "Digital Electronics",
            "combinational_circuits",
            List.of(
                    "combinational_circuits_09",
                    "combinational_circuits_10",
                    "combinational_circuits_11",
                    "combinational_circuits_12",
                    "combinational_circuits_13"
            )
    );
}
