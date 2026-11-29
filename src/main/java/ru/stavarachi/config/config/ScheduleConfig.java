package ru.stavarachi.config.config;

import java.util.List;

public record ScheduleConfig(
        List<String> listOfSheet,
        TimeSlots timeSlots,
        Breaks breaks,
        List<String> groups,
        Changes changes
) {
    public record TimeSlots(
            List<String> monday,
            List<String> defaults
    ) {}

    public record Breaks(
            List<String> monday,
            List<String> defaults
    ) {}

    public record Changes(
            String pairs,
            String classroom
    ) {}
}
