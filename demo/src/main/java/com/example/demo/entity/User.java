package com.example.demo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {

    @Id
    private Integer id;

    private String name;
    private String surname;
    private String telephoneNum;
    protected String passportNum;

    @ManyToOne
    @JoinColumn(name = "residentCityId")
    private City residentCity;

    protected User() {
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSurname() {
        return surname;
    }

    public String getTelephoneNum() {
        return telephoneNum;
    }    

    private String getPassportNum() {
        return passportNum;
    }

    public City getResidentCity() {
        return residentCity;
    }
}