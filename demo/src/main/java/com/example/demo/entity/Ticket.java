package com.example.demo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "tripId")
    private Trip trip;

    @ManyToOne
    @JoinColumn(name = "userId")
    private User user;

    private LocalDateTime cancelledAt;
    
    private Integer date;

    protected Ticket() {
    }

    public Integer getId() {
        return id;
    }

    public Trip getTrip() {
        return trip;
    }
    
    public User getUser() {
        return user;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public Integer getDate() {
        return date;
    }
}