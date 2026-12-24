package com.epam.microservices.resourceservice.service.impl;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Component
class SongClient {

    private final RestClient client;

    SongClient(@LoadBalanced RestClient.Builder builder, @Value("${song-service.base-url}") String baseUrl) {
        HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(5));
        this.client = builder.baseUrl(baseUrl).requestFactory(requestFactory).build();
    }

    boolean create(int id, Mp3MetadataExtractor.Tags tags) {
        var request = new CreateSong(id, tags.name(), tags.artist(), tags.album(), tags.duration(), tags.year());
        try {
            client.post().uri("/songs").contentType(MediaType.APPLICATION_JSON)
                    .body(request).retrieve().toBodilessEntity();
            return true;
        } catch (HttpClientErrorException.Conflict exception) {
            // A standalone song may already own this ID. The caller can try the next ID.
            return false;
        } catch (HttpClientErrorException.BadRequest exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "MP3 tags do not meet the song metadata requirements", exception);
        }
    }

    void delete(List<Integer> ids) {
        String csv = ids.stream().map(String::valueOf).collect(Collectors.joining(","));
        client.delete().uri(uri -> uri.path("/songs").queryParam("id", csv).build())
                .retrieve().toBodilessEntity();
    }

    private record CreateSong(int id, String name, String artist, String album, String duration, String year) {}
}
