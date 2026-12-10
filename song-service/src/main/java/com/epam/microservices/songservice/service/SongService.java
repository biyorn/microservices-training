package com.epam.microservices.songservice.service;

import java.util.List;

public interface SongService {

    int create(SongDto metadata);

    SongDto get(String id);

    List<Integer> delete(String ids);
}
