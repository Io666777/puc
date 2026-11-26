package com.example.demo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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

    public Ticket(Trip trip, User user) {
        this.trip = trip;
        this.user = user;
        var departureDate = trip.getDepartureAt().toLocalDate();
        this.date = departureDate.getYear() * 10000
                + departureDate.getMonthValue() * 100 + departureDate.getDayOfMonth();
    }

    public void cancel(LocalDateTime cancelledAt) {
        if (this.cancelledAt == null) {
            this.cancelledAt = Objects.requireNonNull(cancelledAt);
        }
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