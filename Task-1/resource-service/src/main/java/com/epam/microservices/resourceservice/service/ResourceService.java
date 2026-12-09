package com.epam.microservices.resourceservice.service;

import java.util.List;

public interface ResourceService {

    int upload(byte[] audio);

    byte[] get(String id);

    List<Integer> delete(String ids);
}
