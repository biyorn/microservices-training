package com.epam.microservices.resourceservice.controller;

import java.util.List;

import com.epam.microservices.resourceservice.service.ResourceService;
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
@RequestMapping("/resources")
public class ResourceController {

    private static final String MP3 = "audio/mpeg";

    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @PostMapping(consumes = MP3, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<IdResponse> uploadResource(@RequestBody(required = false) byte[] audioData) {
        return ResponseEntity.ok(new IdResponse(resourceService.upload(audioData)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> getResource(@PathVariable String id) {
        return ResponseEntity.ok().contentType(MediaType.valueOf(MP3)).body(resourceService.get(id));
    }

    @DeleteMapping
    public ResponseEntity<IdsResponse> deleteResources(@RequestParam("id") String ids) {
        return ResponseEntity.ok(new IdsResponse(resourceService.delete(ids)));
    }

    public record IdResponse(int id) {}
    public record IdsResponse(List<Integer> ids) {}
}
