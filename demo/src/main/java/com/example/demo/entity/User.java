package com.example.demo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;
    private String surname;
    private String telephoneNum;
    private String passportNum;

    @ManyToOne
    @JoinColumn(name = "residentCityId")
    private City residentCity;

    protected User() {
    }

    public User(String name, String surname, String telephoneNum, String passportNum, City residentCity) {
        updateDetails(name, surname, telephoneNum, passportNum, residentCity);
    }

    public void updateDetails(
            String name, String surname, String telephoneNum, String passportNum, City residentCity) {
        this.name = name;
        this.surname = surname;
        this.telephoneNum = telephoneNum;
        this.passportNum = passportNum;
        this.residentCity = residentCity;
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