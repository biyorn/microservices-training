package com.epam.microservices.songservice.controller;

import java.util.List;

import com.epam.microservices.songservice.service.SongDto;
import com.epam.microservices.songservice.service.SongService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/songs", produces = MediaType.APPLICATION_JSON_VALUE)
public class SongController {

    private final SongService songs;

    public SongController(SongService songs) {
        this.songs = songs;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<IdResponse> create(@Valid @RequestBody SongDto metadata) {
        return ResponseEntity.ok(new IdResponse(songs.create(metadata)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SongDto> get(@PathVariable String id) {
        return ResponseEntity.ok(songs.get(id));
    }

    @DeleteMapping
    public ResponseEntity<IdsResponse> delete(@RequestParam("id") String ids) {
        return ResponseEntity.ok(new IdsResponse(songs.delete(ids)));
    }

    public record IdResponse(int id) {}
    public record IdsResponse(List<Integer> ids) {}
}
