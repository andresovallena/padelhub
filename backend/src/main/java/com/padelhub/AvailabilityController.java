package com.padelhub;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.time.Clock;
import java.time.ZoneId;
import java.time.Instant;



@RestController
public class AvailabilityController {

    private final TimeSlotGenerator slotGenerator = new TimeSlotGenerator();

    private final Clock clock = Clock.system(ZoneId.of("Europe/Berlin"))

    @GetMapping("/availability")
    public List<TimeSlotGenerator.TimeSlot> getAvailability(
            @RequestParam("date")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,

            @RequestParam("from")
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime from,

            @RequestParam("minutes")
            int minutes) {

            if (minutes != 60 && minutes != 90 && minutes != 120){
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Duration must be 60, 90, or 120 minutes"
                );
            }

            LocalDate today = LocalDate.now(clock);

            if (date.isBefore(today)) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Search date must be today or later"
                );
            }

            return slotGenerator.generate(from, minutes);
    }

}