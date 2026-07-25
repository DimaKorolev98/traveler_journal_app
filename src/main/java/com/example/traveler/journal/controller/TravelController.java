package com.example.traveler.journal.controller;


import com.example.traveler.journal.model.Travel;
import com.example.traveler.journal.service.TravelService;
import com.example.traveler.journal.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Controller
public class TravelController {
    
    private final TravelService travelService;
    private final UserService userService;
    
    public TravelController(TravelService travelService, UserService userService) {
        this.travelService = travelService;
        this.userService = userService;
    }
    
    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        String username = authentication.getName();
        var user = userService.findByUsername(username).orElseThrow();
        List<Travel> userTravels = travelService.getUserTravels(user.getId());
        model.addAttribute("travels", userTravels);
        model.addAttribute("username", username);
        return "dashboard";
    }
    
    @GetMapping("/travels/new")
    public String showCreateForm(Model model) {
        model.addAttribute("travel", new Travel());
        return "travel-form";
    }
    
    @PostMapping("/travels")
    public String createTravel(@ModelAttribute Travel travel,
                               @RequestParam(required = false) String culturalSites,
                               @RequestParam(required = false) String placesToVisitStr,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        try {
            // Parse string inputs to lists
            if (culturalSites != null && !culturalSites.isEmpty()) {
                travel.setCulturalHeritageSites(Arrays.asList(culturalSites.split(",")));
            }
            if (placesToVisitStr != null && !placesToVisitStr.isEmpty()) {
                travel.setPlacesToVisit(Arrays.asList(placesToVisitStr.split(",")));
            }
            
            // Set default dates if not provided
            if (travel.getStartDate() == null) {
                travel.setStartDate(LocalDate.now());
            }
            if (travel.getEndDate() == null) {
                travel.setEndDate(LocalDate.now().plusDays(7));
            }
            
            travelService.createTravel(travel, authentication.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Путешествие успешно создано!");
            return "redirect:/dashboard";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/travels/new";
        }
    }
    
    @GetMapping("/travels/{id}")
    public String viewTravel(@PathVariable Long id, Model model, Authentication authentication) {
        var travel = travelService.getTravelById(id)
                .orElseThrow(() -> new RuntimeException("Путешествие не найдено"));
        model.addAttribute("travel", travel);
        model.addAttribute("currentUser", authentication.getName());
        return "travel-detail";
    }
    
    @GetMapping("/travels/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, Authentication authentication) {
        var travel = travelService.getTravelById(id)
                .orElseThrow(() -> new RuntimeException("Путешествие не найдено"));
        
        if (!travel.getUser().getUsername().equals(authentication.getName())) {
            return "redirect:/dashboard";
        }
        
        model.addAttribute("travel", travel);
        model.addAttribute("isEdit", true);
        return "travel-form";
    }
    
    @PostMapping("/travels/{id}/edit")
    public String updateTravel(@PathVariable Long id,
                               @ModelAttribute Travel travel,
                               @RequestParam(required = false) String culturalSites,
                               @RequestParam(required = false) String placesToVisitStr,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        try {
            if (culturalSites != null && !culturalSites.isEmpty()) {
                travel.setCulturalHeritageSites(Arrays.asList(culturalSites.split(",")));
            }
            if (placesToVisitStr != null && !placesToVisitStr.isEmpty()) {
                travel.setPlacesToVisit(Arrays.asList(placesToVisitStr.split(",")));
            }
            
            travelService.updateTravel(id, travel, authentication.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Путешествие обновлено!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/travels/" + id;
    }
    
    @PostMapping("/travels/{id}/delete")
    public String deleteTravel(@PathVariable Long id,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        try {
            travelService.deleteTravel(id, authentication.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Путешествие удалено!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/dashboard";
    }
    
    @GetMapping("/explore")
    public String explore(Model model) {
        List<Travel> allTravels = travelService.getAllPublicTravels();
        model.addAttribute("travels", allTravels);
        return "explore";
    }
    
    @GetMapping("/search")
    public String search(@RequestParam String location, Model model) {
        List<Travel> searchResults = travelService.searchByLocation(location);
        model.addAttribute("travels", searchResults);
        model.addAttribute("searchQuery", location);
        return "explore";
    }
}