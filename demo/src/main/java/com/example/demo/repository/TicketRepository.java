package com.example.demo.repository;

import com.example.demo.entity.Ticket;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface TicketRepository extends JpaRepository<Ticket, Integer> {
    long countByTrip_IdAndCancelledAtIsNull(Integer tripId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Ticket> findOneById(Integer id);

    @Query("""
            select u.id as userId, u.surname as surname, u.name as name,
                   t.id as ticketId, trip.id as tripId, trip.departureAt as departureAt,
                   origin.name as originName, destination.name as destinationName,
                   trip.bus.id as busId, t.cancelledAt as cancelledAt
            from Ticket t join t.user u join t.trip trip join trip.route route
            join route.startCity origin join route.endCity destination
            order by u.surname, u.name, u.id, trip.departureAt, t.id
            """)
    List<BuyerTicket> findBuyerTickets();

    interface BuyerTicket {
        Integer getUserId();
        String getSurname();
        String getName();
        Integer getTicketId();
        Integer getTripId();
        LocalDateTime getDepartureAt();
        String getOriginName();
        String getDestinationName();
        Integer getBusId();
        LocalDateTime getCancelledAt();
    }
}
