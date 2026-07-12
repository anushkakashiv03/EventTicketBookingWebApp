package com.EventTicketBookingWebApp.EventTicketBookingWebApp.Service;

import com.EventTicketBookingWebApp.EventTicketBookingWebApp.Model.Booking;
import com.EventTicketBookingWebApp.EventTicketBookingWebApp.Model.DTO.BookingDTO;
import com.EventTicketBookingWebApp.EventTicketBookingWebApp.Model.Shows;
import com.EventTicketBookingWebApp.EventTicketBookingWebApp.Model.Admin;
import com.EventTicketBookingWebApp.EventTicketBookingWebApp.Model.User;
import com.EventTicketBookingWebApp.EventTicketBookingWebApp.Repository.AdminRepo;
import com.EventTicketBookingWebApp.EventTicketBookingWebApp.Repository.BookingRepo;
import com.EventTicketBookingWebApp.EventTicketBookingWebApp.Repository.ShowRepo;
import com.EventTicketBookingWebApp.EventTicketBookingWebApp.Repository.UserRepo;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ShowService {

    @Autowired
    ShowRepo showRepo;

    @Autowired
    AdminRepo adminRepo;

    @Autowired
    UserRepo userRepo;

    @Autowired
    BookingRepo bookingRepo;

    @Autowired
    EmailService emailService;

    public String addShow(Shows show) {
        Admin admin = adminRepo.findByAdminName("admin");
        if(admin != null && admin.getStatus().equals("Logged In")){
            // Initialize new seat system fields with defaults if not provided
            if(show.getTotalSeats() == null) show.setTotalSeats(0);
            if(show.getBookedSeats() == null) show.setBookedSeats(0);
            if(show.getTicketPrice() == null) show.setTicketPrice(0.0);
            
            showRepo.save(show);
            return "Show Added Successfully";
        }else{
            return "Admin Login Required!";
        }
    }

    public String updateShow(Shows show) {
        Admin admin = adminRepo.findByAdminName("admin");
        if(admin != null && admin.getStatus().equals("Logged In")){
            if(!showRepo.existsByShowName(show.getShowName())){
                return "Show Not Found";
            }
            Shows existingShow = showRepo.findByShowName(show.getShowName());
            // Update only non-null fields
            if(show.getShowDesc() != null) existingShow.setShowDesc(show.getShowDesc());
            if(show.getVenue() != null) existingShow.setVenue(show.getVenue());
            if(show.getDate() != null) existingShow.setDate(show.getDate());
            if(show.getTime() != null) existingShow.setTime(show.getTime());
            if(show.getCategory() != null) existingShow.setCategory(show.getCategory());
            if(show.getImageUrl() != null) existingShow.setImageUrl(show.getImageUrl());
            
            // Update new seat system fields
            if(show.getTicketPrice() != null) existingShow.setTicketPrice(show.getTicketPrice());
            if(show.getTotalSeats() != null) existingShow.setTotalSeats(show.getTotalSeats());
            // Note: bookedSeats should not be manually updated, only through booking/cancel
            
            // Update legacy fields (for backward compatibility)
            if(show.getPlatinumPrice() != null) existingShow.setPlatinumPrice(show.getPlatinumPrice());
            if(show.getPlatinumSeats() != null) existingShow.setPlatinumSeats(show.getPlatinumSeats());
            if(show.getGoldPrice() != null) existingShow.setGoldPrice(show.getGoldPrice());
            if(show.getGoldSeats() != null) existingShow.setGoldSeats(show.getGoldSeats());
            if(show.getSilverPrice() != null) existingShow.setSilverPrice(show.getSilverPrice());
            if(show.getSilverSeats() != null) existingShow.setSilverSeats(show.getSilverSeats());
            
            showRepo.save(existingShow);
            return "Show Updated Successfully";
        }else{
            return "Admin Login Required!";
        }
    }

    public String removeShow(String showName) {
        Admin admin = adminRepo.findByAdminName("admin");
        if(admin != null && admin.getStatus().equals("Logged In")){
            if(!showRepo.existsByShowName(showName)){
                return "Show Not Found";
            }
            Shows show = showRepo.findByShowName(showName);
            showRepo.delete(show);
            return "Show deleted Successfully";
        }else{
            return "Admin Login Required!";
        }
    }

    public List<Shows> getAllShows() {
        return showRepo.findAll();
    }

    public Shows getShowByName(String showName) {
        return showRepo.findByShowName(showName);
    }

    public List<Shows> searchShows(String keyword) {
        return showRepo.findByShowNameContainingIgnoreCase(keyword);
    }

    public List<Shows> filterByCategory(String category) {
        return showRepo.findByCategory(category);
    }

    public List<Shows> filterByDate(String date) {
        return showRepo.findByDate(date);
    }

    public List<Shows> filterByCategoryAndDate(String category, String date) {
        return showRepo.findByCategoryAndDate(category, date);
    }

    public String ticketBooking(@NotNull BookingDTO bookingDTO) {
        // STEP 1: Check if user exists in database (registered user)
        User user = userRepo.findByUserEmail(bookingDTO.getUserEmail());
        if(user == null){
            return "User not found! Please register first.";
        }
        
        // STEP 2: No authentication check needed - frontend handles session
        // For a beginner-level project, we trust the frontend session management
        // User existence in DB is sufficient validation
        
        if(showRepo.existsByShowName(bookingDTO.getShowName())){
            Shows shows = showRepo.findByShowName(bookingDTO.getShowName());

            // Validate ticket count
            if(bookingDTO.getTickets() <= 0) {
                return "Ticket count must be greater than 0";
            }

            // Check which system this show uses
            boolean usesNewSystem = (shows.getTotalSeats() != null && shows.getBookedSeats() != null && shows.getTicketPrice() != null);
            
            if(usesNewSystem) {
                // NEW SEAT MANAGEMENT SYSTEM
                int availableSeats = shows.getAvailableSeats();
                
                if(availableSeats <= 0) {
                    return "Sorry! This event is SOLD OUT";
                }
                
                if(availableSeats < bookingDTO.getTickets()) {
                    return "Only " + availableSeats + " seats available. Please select fewer tickets.";
                }
                
                // Update booked seats
                shows.setBookedSeats(shows.getBookedSeats() + bookingDTO.getTickets());
                showRepo.save(shows);
                
                // Calculate total amount
                double totalAmount = bookingDTO.getTickets() * shows.getTicketPrice();
                
                // Create booking record with new schema
                Booking booking = new Booking();
                booking.setUserEmail(bookingDTO.getUserEmail());
                booking.setShowName(bookingDTO.getShowName());
                booking.setShowId(shows.getId());
                booking.setNumberOfTickets(bookingDTO.getTickets());
                booking.setTicketPrice(shows.getTicketPrice());
                booking.setTotalAmount(totalAmount);
                booking.setBookingStatus("CONFIRMED");
                booking.setPaymentStatus("SUCCESS");
                booking.setPaymentMode("Demo Payment");
                bookingRepo.save(booking);
                
                // Send email notification
                try {
                    emailService.sendBookingMail(
                        bookingDTO.getUserEmail(),
                        bookingDTO.getShowName(),
                        shows.getVenue(),
                        "Standard",
                        bookingDTO.getTickets(),
                        (int) shows.getTicketPrice().doubleValue(),
                        (int) totalAmount
                    );
                } catch(Exception e) {
                    // Email failed but booking succeeded - not critical
                }
                
                return "Ticket booked successfully! Booking ID: " + booking.getBookingId() + 
                       ". Total Amount: ₹" + totalAmount;
                
            } else {
                // LEGACY SYSTEM (Platinum/Gold/Silver)
                int totalPrice = 0;
                
                if(bookingDTO.getClassType() == null || bookingDTO.getClassType().isEmpty()) {
                    return "Please select a ticket class";
                }
                
                if(bookingDTO.getClassType().equals("platinum")){
                    if(shows.getPlatinumSeats() <= 0){
                        return "No seats available in Platinum class";
                    }
                    if(shows.getPlatinumSeats() >= bookingDTO.getTickets()){
                        shows.setPlatinumSeats(shows.getPlatinumSeats()-bookingDTO.getTickets());
                        totalPrice = bookingDTO.getTickets()* shows.getPlatinumPrice();
                    }else{
                        return "Only " + shows.getPlatinumSeats() + " seats available in Platinum class";
                    }
                }else if(bookingDTO.getClassType().equals("gold")){
                    if(shows.getGoldSeats() <= 0){
                        return "No seats available in Gold class";
                    }
                    if(shows.getGoldSeats() >= bookingDTO.getTickets()){
                        shows.setGoldSeats(shows.getGoldSeats()-bookingDTO.getTickets());
                        totalPrice = bookingDTO.getTickets()* shows.getGoldPrice();
                    }else{
                        return "Only " + shows.getGoldSeats() + " seats available in Gold class";
                    }
                }
                else if(bookingDTO.getClassType().equals("silver")){
                    if(shows.getSilverSeats() <= 0){
                        return "No seats available in Silver class";
                    }
                    if(shows.getSilverSeats() >= bookingDTO.getTickets()){
                        shows.setSilverSeats(shows.getSilverSeats()-bookingDTO.getTickets());
                        totalPrice = bookingDTO.getTickets()* shows.getSilverPrice();
                    }else{
                        return "Only " + shows.getSilverSeats() + " seats available in Silver class";
                    }
                }
                else{
                    return bookingDTO.getClassType()+" type does not exist! Please select platinum, gold, or silver.";
                }
                
                // Save updated show seats
                showRepo.save(shows);
                
                // Create booking record (old schema)
                Booking booking = new Booking();
                booking.setUserEmail(bookingDTO.getUserEmail());
                booking.setShowName(bookingDTO.getShowName());
                booking.setClassType(bookingDTO.getClassType());
                booking.setTicketCount(bookingDTO.getTickets());
                booking.setTotalPrice(totalPrice);
                booking.setBookingStatus("CONFIRMED");
                bookingRepo.save(booking);
                
                // Send email notification
                try {
                    emailService.sendBookingMail(
                        bookingDTO.getUserEmail(),
                        bookingDTO.getShowName(),
                        shows.getVenue(),
                        bookingDTO.getClassType(),
                        bookingDTO.getTickets(),
                        totalPrice / bookingDTO.getTickets(),
                        totalPrice
                    );
                } catch(Exception e) {
                    // Email failed but booking succeeded - not critical
                }
                
                return "Ticket booked successfully! Booking ID: " + booking.getBookingId() + ". Total: ₹" + totalPrice;
            }
        }else{
            return "Show does not exist!";
        }
    }

    public List<Booking> getUserBookings(String userEmail) {
        return bookingRepo.findByUserEmailOrderByBookingDateDesc(userEmail);
    }

    public String cancelBooking(Long bookingId, String userEmail) {
        Booking booking = bookingRepo.findByBookingId(bookingId);
        
        if(booking == null){
            return "Booking not found";
        }
        
        if(!booking.getUserEmail().equals(userEmail)){
            return "Unauthorized! This booking does not belong to you";
        }
        
        if(booking.getBookingStatus().equals("CANCELLED")){
            return "Booking is already cancelled";
        }
        
        // Update booking status
        booking.setBookingStatus("CANCELLED");
        bookingRepo.save(booking);
        
        // Restore seats
        Shows show = showRepo.findByShowName(booking.getShowName());
        if(show != null){
            // Check if show uses new seat system
            if(show.getTotalSeats() != null && show.getBookedSeats() != null) {
                // NEW SYSTEM: Restore seats to bookedSeats
                int ticketsToRestore = booking.getNumberOfTickets() != null ? 
                                      booking.getNumberOfTickets() : 
                                      (booking.getTicketCount() != null ? booking.getTicketCount() : 0);
                show.setBookedSeats(show.getBookedSeats() - ticketsToRestore);
                showRepo.save(show);
            } else {
                // LEGACY SYSTEM: Restore to class-based seats
                if(booking.getClassType() != null) {
                    if(booking.getClassType().equals("platinum")){
                        show.setPlatinumSeats(show.getPlatinumSeats() + booking.getTicketCount());
                    }else if(booking.getClassType().equals("gold")){
                        show.setGoldSeats(show.getGoldSeats() + booking.getTicketCount());
                    }else if(booking.getClassType().equals("silver")){
                        show.setSilverSeats(show.getSilverSeats() + booking.getTicketCount());
                    }
                    showRepo.save(show);
                }
            }
        }
        
        return "Booking cancelled successfully. Seats have been restored.";
    }
}
