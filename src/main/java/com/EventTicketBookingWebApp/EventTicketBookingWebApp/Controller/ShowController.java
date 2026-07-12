package com.EventTicketBookingWebApp.EventTicketBookingWebApp.Controller;


import com.EventTicketBookingWebApp.EventTicketBookingWebApp.Model.Booking;
import com.EventTicketBookingWebApp.EventTicketBookingWebApp.Model.DTO.BookingDTO;
import com.EventTicketBookingWebApp.EventTicketBookingWebApp.Model.Shows;
import com.EventTicketBookingWebApp.EventTicketBookingWebApp.Service.ShowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("shows")
@Tag(name="Show Controller", description = "Admin can add, update and remove shows, and Users can book tickets for shows and events.")
public class ShowController {

    @Autowired
    ShowService showService;

    @PostMapping("addShow")
    @Operation(
            summary = "Add Shows/Events",
            description = "Admin can add shows and events by Show details, only if admin is logged in."
    )
    private String addShow(@RequestBody Shows show){
        return showService.addShow(show);
    }

    @PutMapping("updateShow")
    @Operation(
            summary = "Update Shows/Events",
            description = "Admin can update shows and events by Show details, only if admin is logged in."
    )
    private String updateShow(@RequestBody Shows show){
        return showService.updateShow(show);
    }

    @GetMapping("allShows")
    @Operation(
            summary = "Get All Shows/Events",
            description = "Get all shows and events details."
    )
    private List<Shows> getAllShows(){
        return showService.getAllShows();
    }

    @GetMapping("getShow")
    @Operation(
            summary = "Get Show by Name",
            description = "Get detailed information about a specific show."
    )
    private Shows getShow(@RequestParam String showName){
        return showService.getShowByName(showName);
    }

    @GetMapping("search")
    @Operation(
            summary = "Search Shows",
            description = "Search shows by name keyword."
    )
    private List<Shows> searchShows(@RequestParam String keyword){
        return showService.searchShows(keyword);
    }

    @GetMapping("filterByCategory")
    @Operation(
            summary = "Filter by Category",
            description = "Filter shows by category."
    )
    private List<Shows> filterByCategory(@RequestParam String category){
        return showService.filterByCategory(category);
    }

    @GetMapping("filterByDate")
    @Operation(
            summary = "Filter by Date",
            description = "Filter shows by date."
    )
    private List<Shows> filterByDate(@RequestParam String date){
        return showService.filterByDate(date);
    }

    @GetMapping("filter")
    @Operation(
            summary = "Filter by Category and Date",
            description = "Filter shows by both category and date."
    )
    private List<Shows> filter(@RequestParam(required = false) String category, 
                                @RequestParam(required = false) String date){
        if(category != null && date != null){
            return showService.filterByCategoryAndDate(category, date);
        }else if(category != null){
            return showService.filterByCategory(category);
        }else if(date != null){
            return showService.filterByDate(date);
        }else{
            return showService.getAllShows();
        }
    }

    @PostMapping("removeShow")
    @Operation(
            summary = "Remove Shows/Events",
            description = "Admin can remove shows and events by Show details, only if admin is logged in."
    )
    private String removeShow(@RequestParam String showName){
        return showService.removeShow(showName);
    }


    @PostMapping("book")
    @Operation(
            summary = "Book Tickets for Shows/Events",
            description = "Users can book tickets for shows and events, only if users are logged in."
    )
    private String ticketBooking(@RequestBody BookingDTO bookingDTO){
        return showService.ticketBooking(bookingDTO);
    }

    @GetMapping("myBookings")
    @Operation(
            summary = "Get User Bookings",
            description = "Get all bookings for a logged-in user."
    )
    private List<Booking> getUserBookings(@RequestParam String userEmail){
        return showService.getUserBookings(userEmail);
    }

    @PostMapping("cancelBooking")
    @Operation(
            summary = "Cancel Booking",
            description = "User can cancel their booking."
    )
    private String cancelBooking(@RequestParam Long bookingId, @RequestParam String userEmail){
        return showService.cancelBooking(bookingId, userEmail);
    }
}
