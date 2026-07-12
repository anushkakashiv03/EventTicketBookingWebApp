package com.EventTicketBookingWebApp.EventTicketBookingWebApp.Repository;

import com.EventTicketBookingWebApp.EventTicketBookingWebApp.Model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepo extends JpaRepository<Booking, Long> {
    List<Booking> findByUserEmailOrderByBookingDateDesc(String userEmail);
    Booking findByBookingId(Long bookingId);
    List<Booking> findByUserEmailAndBookingStatus(String userEmail, String status);
    Long countByBookingStatus(String status);
    List<Booking> findByShowId(Long showId);
}
