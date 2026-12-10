package com.padelhub;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;


@RestController
public class CourtController {

    private final List<CourtResponse> courts = List.of(
        new CourtResponse(1L, "Court 1"),
        new CourtResponse(2L, "Court 2"),
        new CourtResponse(3L, "Court 3")
    );

    @GetMapping("/courts")
    public List<CourtResponse> getCourt() {
        return courts;
    }

    @GetMapping("courts/{id}")
    public CourtResponse getCourt(@PathVariable("id") long id) {
        for (CourtResponse court: courts) {
            if (court.id() == id) {
                return court;
            }
        }

        throw new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Court not found"
        );
    }


    public record CourtResponse(long id, String name) {}
}