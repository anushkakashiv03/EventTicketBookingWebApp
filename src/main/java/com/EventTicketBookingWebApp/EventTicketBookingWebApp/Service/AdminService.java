package com.EventTicketBookingWebApp.EventTicketBookingWebApp.Service;

import com.EventTicketBookingWebApp.EventTicketBookingWebApp.Model.Admin;
import com.EventTicketBookingWebApp.EventTicketBookingWebApp.Model.DTO.AdminStatsDTO;
import com.EventTicketBookingWebApp.EventTicketBookingWebApp.Repository.AdminRepo;
import com.EventTicketBookingWebApp.EventTicketBookingWebApp.Repository.BookingRepo;
import com.EventTicketBookingWebApp.EventTicketBookingWebApp.Repository.ShowRepo;
import com.EventTicketBookingWebApp.EventTicketBookingWebApp.Repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    @Autowired
    AdminRepo adminRepo;
    
    @Autowired
    UserRepo userRepo;
    
    @Autowired
    ShowRepo showRepo;
    
    @Autowired
    BookingRepo bookingRepo;


    public String adminLogin(String name, String password) {
        try {
            Admin admin = adminRepo.findByAdminNameAndAdminPassword(name, password);
            if(admin != null) {
                admin.setStatus("Logged In");
                adminRepo.save(admin);
                return "Admin Logged In Successfully";
            }
            return "Invalid Credential";
        } catch (Exception e) {
            return "Invalid Credential";
        }
    }

    public String adminLogout(String adminName) {
        Admin admin = adminRepo.findByAdminName(adminName);

        if(admin.getStatus().equals("Logged In")){
            admin.setStatus("Logged Out");
            adminRepo.save(admin);
            return "Logout Successfully";
        }else{
            return "Admin is not Logged In";
        }
    }
    
    public AdminStatsDTO getAdminStats() {
        AdminStatsDTO stats = new AdminStatsDTO();
        stats.setTotalUsers(userRepo.count());
        stats.setTotalEvents(showRepo.count());
        stats.setTotalBookings(bookingRepo.countByBookingStatus("CONFIRMED"));
        
        Long ticketsSold = bookingRepo.findAll().stream()
            .filter(b -> "CONFIRMED".equals(b.getBookingStatus()))
            .mapToLong(b -> b.getNumberOfTickets() != null ? b.getNumberOfTickets() : 
                           (b.getTicketCount() != null ? b.getTicketCount() : 0))
            .sum();
        stats.setTotalTicketsSold(ticketsSold);
        
        Double revenue = bookingRepo.findAll().stream()
            .filter(b -> "CONFIRMED".equals(b.getBookingStatus()))
            .mapToDouble(b -> b.getTotalAmount() != null ? b.getTotalAmount() : 
                             (b.getTotalPrice() != null ? b.getTotalPrice() : 0.0))
            .sum();
        stats.setTotalRevenue(revenue);
        
        return stats;
    }
}
