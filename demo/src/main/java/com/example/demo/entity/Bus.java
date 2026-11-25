package com.example.demo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "buses")
public class Bus {

    @Id
    private Integer id;

    private Integer seats;

    protected Bus() {
    }

    public Integer getId() {
        return id;
    }

    public Integer getSeats() {
        return seats;
    }
}