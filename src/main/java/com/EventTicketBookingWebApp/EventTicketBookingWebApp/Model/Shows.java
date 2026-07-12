package com.EventTicketBookingWebApp.EventTicketBookingWebApp.Model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class Shows {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String showName;
    private String showDesc;
    private String venue;
    private String date;
    private String time;
    private String category; // Concert, Theater, Sports, Comedy, etc.
    private String imageUrl; // Event image
    private Double ticketPrice; // Single ticket price
    private Integer totalSeats; // Total seats available
    private Integer bookedSeats = 0; // Seats already booked
    
    // Legacy fields for backward compatibility (if needed)
    private Integer platinumPrice;
    private Integer platinumSeats;
    private Integer goldPrice;
    private Integer goldSeats;
    private Integer silverPrice;
    private Integer silverSeats;
    
    // Calculated field - available seats
    public Integer getAvailableSeats() {
        if (totalSeats == null || bookedSeats == null) return 0;
        return totalSeats - bookedSeats;
    }
    
    // Check if sold out
    public boolean isSoldOut() {
        return getAvailableSeats() <= 0;
    }
    
    // Get status
    public String getStatus() {
        return isSoldOut() ? "Sold Out" : "Active";
    }
}
