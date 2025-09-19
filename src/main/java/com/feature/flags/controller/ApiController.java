package com.feature.flags.controller;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.feature.flags.service.FlipperService;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ApiController {

    @Autowired
    private FlipperService flipperService;

    @GetMapping("/dashboard")
    public Map<String, Object> getDashboard(@RequestParam(required = false, defaultValue = "user123") String userId) {
        Map<String, Object> response = new HashMap<>();
        
        int userHash = Math.abs(userId.hashCode() % 100);
        
        boolean newDashboard = flipperService.isEnabled("new_dashboard", userId);
        boolean betaFeatures = flipperService.isEnabled("beta_features", userId);
        boolean premiumContent = flipperService.isEnabled("premium_content", userId);
        boolean darkMode = flipperService.isEnabled("dark_mode", userId);
        
        response.put("userId", userId);
        response.put("userHash", userHash);
        response.put("features", Map.of(
            "new_dashboard", newDashboard,
            "beta_features", betaFeatures,
            "premium_content", premiumContent,
            "dark_mode", darkMode
        ));
        
        if (newDashboard) {
            response.put("dashboardVersion", "v2.0 (New Dashboard)");
            response.put("layout", "Modern Grid Layout");
        } else {
            response.put("dashboardVersion", "v1.0 (Legacy)");
            response.put("layout", "Classic Layout");
        }
        
        return response;
    }

    @GetMapping("/experiment")
    public Map<String, Object> getExperiment(@RequestParam(required = false, defaultValue = "user123") String userId) {
        Map<String, Object> response = new HashMap<>();
        
        boolean experimentA = flipperService.isEnabled("experiment_a", userId);
        boolean experimentB = flipperService.isEnabled("experiment_b", userId);
        
        response.put("userId", userId);
        response.put("experiments", Map.of(
            "experiment_a", experimentA,
            "experiment_b", experimentB
        ));
        
        String variant = determineVariant(userId, experimentA, experimentB);
        
        response.put("variant", variant);
        response.put("buttonColor", getButtonColor(variant));
        response.put("welcomeMessage", getWelcomeMessage(variant, userId));
        
        return response;
    }

    private String determineVariant(String userId, boolean experimentA, boolean experimentB) {
        if (experimentA) {
            return "variant_a";
        } else if (experimentB) {
            return "variant_b";
        }
        
        int hash = Math.abs(userId.hashCode() % 100);
        if (hash < 33) {
            return "variant_a";
        } else if (hash < 66) {
            return "variant_b";
        } else {
            return "control";
        }
    }

    private String getButtonColor(String variant) {
        switch (variant) {
            case "variant_a": return "#ff6b6b";
            case "variant_b": return "#4ecdc4";
            default: return "#3498db";
        }
    }

    private String getWelcomeMessage(String variant, String userId) {
        switch (variant) {
            case "variant_a": 
                return "Welcome to our amazing platform, " + userId + "! 🚀";
            case "variant_b": 
                return "Discover something incredible today, " + userId + "! ✨";
            default: 
                return "Welcome to our website, " + userId + "!";
        }
    }
}