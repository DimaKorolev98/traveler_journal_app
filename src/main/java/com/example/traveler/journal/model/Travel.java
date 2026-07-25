package com.example.traveler.journal.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "travels")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Travel {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String title;
    
    @Column(length = 2000)
    private String description;
    
    // Местоположение с привязкой к геопозиции
    private String location;
    private Double latitude;
    private Double longitude;
    
    private LocalDate startDate;
    private LocalDate endDate;
    
    // Стоимость путешествия
    private BigDecimal cost;
    
    // Места культурного наследия
    @ElementCollection
    private List<String> culturalHeritageSites;
    
    // Места для посещения
    @ElementCollection
    private List<String> placesToVisit;
    
    // Оценка
    private Double rating;
    
    // Изображение
    private String imageUrl;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    // Manually added getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }
    public List<String> getCulturalHeritageSites() { return culturalHeritageSites; }
    public void setCulturalHeritageSites(List<String> culturalHeritageSites) { this.culturalHeritageSites = culturalHeritageSites; }
    public List<String> getPlacesToVisit() { return placesToVisit; }
    public void setPlacesToVisit(List<String> placesToVisit) { this.placesToVisit = placesToVisit; }
    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}