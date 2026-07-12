package com.EventTicketBookingWebApp.EventTicketBookingWebApp.Model.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDTO {
    private Long bookingId;
    private String userEmail;
    private String showName;
    private Integer numberOfTickets;
    private Double ticketPrice;
    private Double totalAmount;
    private String paymentMode; // Demo Payment
}
