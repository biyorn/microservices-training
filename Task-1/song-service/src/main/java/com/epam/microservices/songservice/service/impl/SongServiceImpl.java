package com.epam.microservices.songservice.service.impl;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.epam.microservices.songservice.repository.Song;
import com.epam.microservices.songservice.repository.SongRepository;
import com.epam.microservices.songservice.service.SongDto;
import com.epam.microservices.songservice.service.SongService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SongServiceImpl implements SongService {

    private final SongRepository repository;

    public SongServiceImpl(SongRepository repository) {
        this.repository = repository;
    }

    @Override
    public int create(SongDto metadata) {
        Song song = new Song(metadata.id(), metadata.name(), metadata.artist(), metadata.album(),
                metadata.duration(), metadata.year());
        if (!repository.insert(song)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Song metadata for resource ID=" + song.id() + " already exists");
        }
        return song.id();
    }

    @Override
    public SongDto get(String value) {
        int id = Ids.parse(value);
        Song song = repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Song metadata for resource ID=" + id + " not found"));
        return new SongDto(song.id(), song.name(), song.artist(), song.album(), song.duration(), song.year());
    }

    @Override
    @Transactional
    public List<Integer> delete(String values) {
        List<Integer> ids = Ids.parseCsv(values);
        Set<Integer> deleted = ids.stream().sorted()
                .filter(repository::deleteById)
                .collect(Collectors.toSet());
        return ids.stream().filter(deleted::contains).toList();
    }
}
