package com.example.demo.repository;

import com.example.demo.entity.Ticket;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface TicketRepository extends JpaRepository<Ticket, Integer> {
    long countByTrip_IdAndCancelledAtIsNull(Integer tripId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Ticket> findOneById(Integer id);
}
