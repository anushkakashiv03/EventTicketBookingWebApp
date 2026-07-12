package com.EventTicketBookingWebApp.EventTicketBookingWebApp.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bookingId;
    
    private String userEmail;
    private String showName;
    private Long showId; // Reference to show
    private Integer numberOfTickets;
    private Double ticketPrice; // Price per ticket
    private Double totalAmount; // Total payment amount
    private String bookingStatus; // CONFIRMED, CANCELLED, PENDING
    private LocalDateTime bookingDate;
    
    // Payment details
    private String paymentStatus; // SUCCESS, PENDING, FAILED
    private String paymentMode; // Demo Payment, Cash, Card, UPI
    private LocalDateTime paymentDate;
    
    // Legacy fields for backward compatibility
    private String classType; // platinum, gold, silver
    private Integer ticketCount;
    private Integer totalPrice;
    
    @PrePersist
    protected void onCreate() {
        bookingDate = LocalDateTime.now();
        if (bookingStatus == null) {
            bookingStatus = "PENDING";
        }
        if (paymentStatus == null) {
            paymentStatus = "PENDING";
        }
    }
    
    // Helper method to confirm booking
    public void confirmBooking() {
        this.bookingStatus = "CONFIRMED";
        this.paymentStatus = "SUCCESS";
        this.paymentMode = "Demo Payment";
        this.paymentDate = LocalDateTime.now();
    }
}
