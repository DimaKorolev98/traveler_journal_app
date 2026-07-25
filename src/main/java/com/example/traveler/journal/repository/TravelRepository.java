package com.example.traveler.journal.repository;


import com.example.traveler.journal.model.Travel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TravelRepository extends JpaRepository<Travel, Long> {
    
    List<Travel> findByUserId(Long userId);
    
    List<Travel> findByUserIdOrderByStartDateDesc(Long userId);
    
    @Query("SELECT t FROM Travel t ORDER BY t.rating DESC")
    List<Travel> findAllOrderByRatingDesc();
    
    List<Travel> findByLocationContainingIgnoreCase(String location);
    
    @Query("SELECT t FROM Travel t WHERE t.user.id = :userId ORDER BY t.startDate DESC")
    List<Travel> findUserTravelsOrdered(Long userId);
}