package com.epam.microservices.resourceservice.repository.impl;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Entity
@Table(name = "resources")
class Resource {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "resource_ids")
    @SequenceGenerator(name = "resource_ids", sequenceName = "resource_id_seq", allocationSize = 1)
    private Integer id;

    @Column(nullable = false, columnDefinition = "bytea")
    private byte[] audio;

    protected Resource() {}

    Resource(byte[] audio) {
        this.audio = audio;
    }

    int id() {
        return id;
    }

    byte[] audio() {
        return audio;
    }
}
