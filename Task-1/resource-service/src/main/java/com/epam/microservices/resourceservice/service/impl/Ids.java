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
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid ID: " + value + ". ID must be a positive integer");
    }

    static List<Integer> parseCsv(String values) {
        if (values.length() > MAX_CSV_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CSV string is too long. Maximum length is 200 characters");
        }
        return Arrays.stream(values.split(",", -1)).map(Ids::parse).distinct().toList();
    }
}
