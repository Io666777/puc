package com.example.demo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "cities")
public class City {

    @Id
    private Integer id;

    private String name;

    protected City() {
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}