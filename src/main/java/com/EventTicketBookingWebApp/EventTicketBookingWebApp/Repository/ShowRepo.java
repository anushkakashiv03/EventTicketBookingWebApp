package com.EventTicketBookingWebApp.EventTicketBookingWebApp.Repository;

import com.EventTicketBookingWebApp.EventTicketBookingWebApp.Model.Shows;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShowRepo extends JpaRepository<Shows, Long> {
    Shows findByShowName(String showName);
    boolean existsByShowName(String showName);
    List<Shows> findByShowNameContainingIgnoreCase(String keyword);
    List<Shows> findByCategory(String category);
    List<Shows> findByDate(String date);
    List<Shows> findByCategoryAndDate(String category, String date);
}
