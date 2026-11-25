package com.example.demo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "routes")
public class Route {

    @Id
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "startCityId")
    private City startCity;

    @ManyToOne
    @JoinColumn(name = "endCityId")
    private City endCity;

    protected Route() {
    }

    public Integer getId() {
        return id;
    }

    public City getStartCity() {
        return startCity;
    }

    public City getEndCity() {
        return endCity;
    }
}