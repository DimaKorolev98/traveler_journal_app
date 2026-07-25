package com.example.traveler.journal.service;


import com.example.traveler.journal.model.Travel;
import com.example.traveler.journal.model.User;
import com.example.traveler.journal.repository.TravelRepository;
import com.example.traveler.journal.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TravelService {
    
    private final TravelRepository travelRepository;
    private final UserRepository userRepository;
    
    public TravelService(TravelRepository travelRepository, UserRepository userRepository) {
        this.travelRepository = travelRepository;
        this.userRepository = userRepository;
    }
    
    public Travel createTravel(Travel travel, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        travel.setUser(user);
        return travelRepository.save(travel);
    }
    
    public List<Travel> getUserTravels(Long userId) {
        return travelRepository.findUserTravelsOrdered(userId);
    }
    
    public List<Travel> getAllPublicTravels() {
        return travelRepository.findAllOrderByRatingDesc();
    }
    
    public Optional<Travel> getTravelById(Long id) {
        return travelRepository.findById(id);
    }
    
    public Travel updateTravel(Long travelId, Travel updatedTravel, String username) {
        Travel existingTravel = travelRepository.findById(travelId)
                .orElseThrow(() -> new RuntimeException("Путешествие не найдено"));
        
        if (!existingTravel.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Нет прав на редактирование");
        }
        
        existingTravel.setTitle(updatedTravel.getTitle());
        existingTravel.setDescription(updatedTravel.getDescription());
        existingTravel.setLocation(updatedTravel.getLocation());
        existingTravel.setLatitude(updatedTravel.getLatitude());
        existingTravel.setLongitude(updatedTravel.getLongitude());
        existingTravel.setStartDate(updatedTravel.getStartDate());
        existingTravel.setEndDate(updatedTravel.getEndDate());
        existingTravel.setCost(updatedTravel.getCost());
        existingTravel.setCulturalHeritageSites(updatedTravel.getCulturalHeritageSites());
        existingTravel.setPlacesToVisit(updatedTravel.getPlacesToVisit());
        existingTravel.setRating(updatedTravel.getRating());
        existingTravel.setImageUrl(updatedTravel.getImageUrl());
        
        return travelRepository.save(existingTravel);
    }
    
    public void deleteTravel(Long travelId, String username) {
        Travel travel = travelRepository.findById(travelId)
                .orElseThrow(() -> new RuntimeException("Путешествие не найдено"));
        
        if (!travel.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Нет прав на удаление");
        }
        
        travelRepository.delete(travel);
    }
    
    public List<Travel> searchByLocation(String location) {
        return travelRepository.findByLocationContainingIgnoreCase(location);
    }
}