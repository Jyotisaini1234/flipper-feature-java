package com.feature.flags.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.feature.flags.service.FlipperService;

@RestController
@RequestMapping("/api/flipper")
@CrossOrigin(origins = "*")
public class FlipperController {

    @Autowired
    private FlipperService flipperService;

    @GetMapping("/features/{featureName}/enabled")
    public ResponseEntity<Map<String, Object>> isFeatureEnabled(
            @PathVariable String featureName,
            @RequestParam(required = false, defaultValue = "anonymous") String actorId) {
        
        boolean enabled = flipperService.isEnabled(featureName, actorId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("feature", featureName);
        response.put("enabled", enabled);
        response.put("actorId", actorId);
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/features/{featureName}/enable")
    public ResponseEntity<Map<String, String>> enableFeature(@PathVariable String featureName) {
        flipperService.enableFeature(featureName);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Feature " + featureName + " enabled");
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/features/{featureName}/disable")
    public ResponseEntity<Map<String, String>> disableFeature(@PathVariable String featureName) {
        flipperService.disableFeature(featureName);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Feature " + featureName + " disabled");
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/features/{featureName}/percentage")
    public ResponseEntity<Map<String, Object>> setPercentageRollout(
            @PathVariable String featureName,
            @RequestBody Map<String, Integer> request) {
        
        try {
            int percentage = request.get("percentage");
            flipperService.setPercentageRollout(featureName, percentage);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Feature " + featureName + " set to " + percentage + "% rollout");
            response.put("success", true);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", e.getMessage());
            response.put("success", false);
            
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/features/{featureName}/actors")
    public ResponseEntity<Map<String, String>> addActor(
            @PathVariable String featureName,
            @RequestBody Map<String, String> request) {
        
        String actorId = request.get("actorId");
        flipperService.addActor(featureName, actorId);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Actor " + actorId + " added to feature " + featureName);
        
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/features/{featureName}/actors")
    public ResponseEntity<Map<String, String>> removeActor(
            @PathVariable String featureName,
            @RequestBody Map<String, String> request) {
        
        String actorId = request.get("actorId");
        flipperService.removeActor(featureName, actorId);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Actor " + actorId + " removed from feature " + featureName);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/features/{featureName}")
    public ResponseEntity<Map<String, Object>> getFeatureStatus(@PathVariable String featureName) {
        return ResponseEntity.ok(flipperService.getFeatureStatus(featureName));
    }

    @GetMapping("/features")
    public ResponseEntity<List<Map<String, Object>>> getAllFeatures() {
        return ResponseEntity.ok(flipperService.getAllFeatures());
    }

    @DeleteMapping("/features/{featureName}")
    public ResponseEntity<Map<String, String>> deleteFeature(@PathVariable String featureName) {
        flipperService.deleteFeature(featureName);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Feature " + featureName + " deleted successfully");
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/features/{featureName}/exists")
    public ResponseEntity<Map<String, Object>> checkFeatureExists(@PathVariable String featureName) {
        boolean exists = flipperService.featureExists(featureName);
        
        Map<String, Object> response = new HashMap<>();
        response.put("feature", featureName);
        response.put("exists", exists);
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/features/{featureName}/singleUser")
    public ResponseEntity<Map<String, String>> enableFeatureForSingleUser(
        @PathVariable String featureName,
        @RequestBody Map<String, String> request) {
    
    String actorId = request.get("actorId");
    flipperService.enableFeatureForSingleUser(featureName, actorId);

    Map<String, String> response = new HashMap<>();
    response.put("message", "Feature " + featureName + " enabled only for user " + actorId);

    return ResponseEntity.ok(response);
}

}