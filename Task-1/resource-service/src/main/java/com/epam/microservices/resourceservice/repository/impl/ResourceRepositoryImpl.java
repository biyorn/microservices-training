package com.epam.microservices.resourceservice.repository.impl;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.epam.microservices.resourceservice.repository.ResourceRepository;
import jakarta.persistence.EntityManager;
import org.hibernate.Session;
import org.springframework.stereotype.Repository;

@Repository
public class ResourceRepositoryImpl implements ResourceRepository {

    private final EntityManager entityManager;

    public ResourceRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public int insert(byte[] audio) {
        Resource resource = new Resource(audio);
        entityManager.persist(resource);
        entityManager.flush();
        return resource.id();
    }

    @Override
    public Optional<byte[]> findById(int id) {
        return Optional.ofNullable(entityManager.find(Resource.class, id)).map(Resource::audio);
    }

    @Override
    public Set<Integer> lockExistingIds(List<Integer> ids) {
        return Set.copyOf(entityManager.unwrap(Session.class).createNativeQuery("""
                SELECT id FROM resources WHERE id IN (:ids) ORDER BY id FOR UPDATE
                """, Integer.class)
                .setParameterList("ids", ids)
                .getResultList());
    }

    @Override
    public void deleteById(int id) {
        entityManager.createQuery("delete from Resource r where r.id = :id")
                .setParameter("id", id)
                .executeUpdate();
    }
}
