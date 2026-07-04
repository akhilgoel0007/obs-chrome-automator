package com.obs.record;

import java.util.List;

public record VideosToRecord(
        String subject,
        String unit,
        List<String> topics
) {}