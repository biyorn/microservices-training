package com.epam.microservices.songservice.repository;

import java.util.Optional;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class SongRepository {

    private final EntityManager entityManager;

    public SongRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Transactional
    public boolean insert(Song song) {
        return entityManager.createNativeQuery("""
                INSERT INTO songs (id, name, artist, album, duration, year)
                VALUES (:id, :name, :artist, :album, :duration, :year)
                ON CONFLICT (id) DO NOTHING
                """)
                .setParameter("id", song.id())
                .setParameter("name", song.name())
                .setParameter("artist", song.artist())
                .setParameter("album", song.album())
                .setParameter("duration", song.duration())
                .setParameter("year", song.year())
                .executeUpdate() == 1;
    }

    public Optional<Song> findById(int id) {
        return Optional.ofNullable(entityManager.find(Song.class, id));
    }

    @Transactional
    public boolean deleteById(int id) {
        return entityManager.createQuery("delete from Song s where s.id = :id")
                .setParameter("id", id)
                .executeUpdate() == 1;
    }
}
