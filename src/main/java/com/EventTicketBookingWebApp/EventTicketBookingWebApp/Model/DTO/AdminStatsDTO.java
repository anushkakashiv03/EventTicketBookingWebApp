package com.EventTicketBookingWebApp.EventTicketBookingWebApp.Model.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminStatsDTO {
    private Long totalUsers;
    private Long totalEvents;
    private Long totalBookings;
    private Long totalTicketsSold;
    private Double totalRevenue;
}
