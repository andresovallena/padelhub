package com.padelhub;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class TimeSlotGenerator {

    public List<TimeSlot> generate(LocalTime from, int minutes) {
        LocalTime opening = LocalTime.of(8, 0);
        LocalTime closing = LocalTime.of(22, 0);
        LocalTime latestStart = closing.minusMinutes(minutes);

        List<TimeSlot> slots = new ArrayList<>();

        for (LocalTime start = opening;
             !start.isAfter(latestStart);
             start = start.plusMinutes(30)) {

            if (!start.isBefore(from)) {
                slots.add(
                    new TimeSlot(start, start.plusMinutes(minutes))
                );
            }
        }

        return slots;
    }

    public record TimeSlot(LocalTime start, LocalTime end) {}
}