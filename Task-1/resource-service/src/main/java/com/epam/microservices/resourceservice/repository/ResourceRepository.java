package com.epam.microservices.resourceservice.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface ResourceRepository {

    int insert(byte[] audio);

    Optional<byte[]> findById(int id);

    Set<Integer> lockExistingIds(List<Integer> ids);

    void deleteById(int id);
}
