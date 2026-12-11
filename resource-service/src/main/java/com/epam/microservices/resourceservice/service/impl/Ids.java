package com.epam.microservices.resourceservice.service.impl;

import java.util.Arrays;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

final class Ids {

    private static final int MAX_CSV_LENGTH = 200;

    private Ids() {}

    static int parse(String value) {
        try {
            if (value.matches("[0-9]+")) {
                int id = Integer.parseInt(value);
                if (id > 0) {
                    return id;
                }
            }
        } catch (NumberFormatException ignored) {
            // The input is numeric but out of range.
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid value '" + value + "' for ID. Must be a positive integer");
    }

    static List<Integer> parseCsv(String values) {
        if (values.length() > MAX_CSV_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CSV string is too long: received " + values.length() + " characters, maximum allowed is " + MAX_CSV_LENGTH);
        }
        return Arrays.stream(values.split(",", -1))
                .map(value -> {
                    try {
                        return parse(value);
                    } catch (ResponseStatusException exception) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                "Invalid ID format: '" + value + "'. Only positive integers are allowed");
                    }
                })
                .distinct()
                .toList();
    }
}
