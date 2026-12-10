package com.epam.microservices.resourceservice.service.impl;

import java.util.List;
import java.util.Set;

import com.epam.microservices.resourceservice.repository.ResourceRepository;
import com.epam.microservices.resourceservice.service.ResourceService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ResourceServiceImpl implements ResourceService {

    private final ResourceRepository repository;
    private final Mp3MetadataExtractor extractor;
    private final SongClient songs;

    public ResourceServiceImpl(ResourceRepository repository, Mp3MetadataExtractor extractor, SongClient songs) {
        this.repository = repository;
        this.extractor = extractor;
        this.songs = songs;
    }

    @Override
    @Transactional
    public int upload(byte[] audio) {
        Mp3MetadataExtractor.Tags tags = extractor.extract(audio);
        int id = repository.insert(audio);
        while (!songs.create(id, tags)) {
            repository.deleteById(id);
            id = repository.insert(audio);
        }
        return id;
    }

    @Override
    public byte[] get(String value) {
        int id = Ids.parse(value);
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource with ID=" + id + " not found"));
    }

    @Override
    @Transactional
    public List<Integer> delete(String values) {
        List<Integer> ids = Ids.parseCsv(values);
        Set<Integer> lockedIds = repository.lockExistingIds(ids);
        List<Integer> existingIds = ids.stream().filter(lockedIds::contains).toList();
        if (!existingIds.isEmpty()) {
            songs.delete(existingIds);
            existingIds.forEach(repository::deleteById);
        }
        return existingIds;
    }
}
