package com.example.demo.repository;

import com.example.demo.entity.Trip;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;

public interface TripRepository extends JpaRepository<Trip, Integer> {
    List<Trip> findByRoute_IdOrderByDepartureAtAsc(Integer routeId);

    List<Trip> findByRoute_IdAndDepartureAtGreaterThanEqualAndDepartureAtLessThanOrderByDepartureAtAsc(
        Integer routeId, LocalDateTime from, LocalDateTime to);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Trip> findOneById(Integer id);
}