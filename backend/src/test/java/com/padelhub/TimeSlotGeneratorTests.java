package com.padelhub;

import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimeSlotGeneratorTests {

    @Test
    void includesSlotEndingExactlyAtClosingTime() {
        // Arrange: prepare the object and expected result.
        TimeSlotGenerator generator = new TimeSlotGenerator();

        List<TimeSlotGenerator.TimeSlot> expected = List.of(
            new TimeSlotGenerator.TimeSlot(
                LocalTime.of(21, 0),
                LocalTime.of(22, 0)
            )
        );

        // Act: execute the behavior.
        List<TimeSlotGenerator.TimeSlot> actual =
            generator.generate(LocalTime.of(21, 0), 60);

        // Assert: compare the result with the expectation.
        assertEquals(expected, actual);
    }

    @Test
    void returnsNoSlotsWhenDurationCannotFitBeforeClosing() {
        // Arrange
        TimeSlotGenerator gen = new TimeSlotGenerator();

        List<TimeSlotGenerator.TimeSlot> expected = List.of(
        );


        // Act
        List<TimeSlotGenerator.TimeSlot> actual =
                gen.generate(LocalTime.of(21, 0), 90);

        // Assert

        assertEquals(expected, actual);
    }
}