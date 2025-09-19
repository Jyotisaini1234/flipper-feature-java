package com.feature.flags.service;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.feature.flags.model.FeatureFlag;
import com.feature.flags.repository.FeatureFlagRepository;

@Service
public class FlipperService {

    @Autowired
    private FeatureFlagRepository featureFlagRepository;

    public boolean isEnabled(String featureName, String actorId) {
        Optional<FeatureFlag> featureOptional = featureFlagRepository.findByFeatureName(featureName);
        
        if (!featureOptional.isPresent()) {
            System.out.println("Feature " + featureName + " not found for user " + actorId);
            return false;
        }
        
        FeatureFlag feature = featureOptional.get();
        
        if (feature.getActors() != null && feature.getActors().contains(actorId)) {
            System.out.println("Feature " + featureName + " enabled for user " + actorId + " via actors list");
            return true;
        }
        
        if (feature.isBooleanEnabled()) {
            System.out.println("Feature " + featureName + " globally enabled for user " + actorId);
            return true;
        }

        if (feature.getPercentageOfActors() != null && feature.getPercentageOfActors() > 0) {
            int userHash = Math.abs(actorId.hashCode() % 100);
            boolean enabledByPercentage = userHash < feature.getPercentageOfActors();
            
            System.out.println(String.format(
                "Feature %s for user %s: hash=%d, percentage=%d, enabled=%b", 
                featureName, actorId, userHash, feature.getPercentageOfActors(), enabledByPercentage
            ));
            
            return enabledByPercentage;
        }

        System.out.println("Feature " + featureName + " disabled for user " + actorId);
        return false;
    }

    public void enableFeature(String featureName) {
        FeatureFlag feature = getOrCreateFeature(featureName);
        feature.setBooleanEnabled(true);
        featureFlagRepository.save(feature);
        System.out.println("Feature " + featureName + " globally enabled");
    }

    public void disableFeature(String featureName) {
        FeatureFlag feature = getOrCreateFeature(featureName);
        feature.setBooleanEnabled(false);
        featureFlagRepository.save(feature);
        System.out.println("Feature " + featureName + " globally disabled");
    }

    public void setPercentageRollout(String featureName, int percentage) {
        if (percentage < 0 || percentage > 100) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100");
        }
        
        FeatureFlag feature = getOrCreateFeature(featureName);
        feature.setPercentageOfActors(percentage);
        featureFlagRepository.save(feature);
        System.out.println("Feature " + featureName + " percentage set to " + percentage + "%");
    }

    public void addActor(String featureName, String actorId) {
        FeatureFlag feature = getOrCreateFeature(featureName);
        feature.addActor(actorId);
        featureFlagRepository.save(feature);
        System.out.println("Actor " + actorId + " added to feature " + featureName);
    }

    public void removeActor(String featureName, String actorId) {
        Optional<FeatureFlag> featureOptional = featureFlagRepository.findByFeatureName(featureName);
        if (featureOptional.isPresent()) {
            FeatureFlag feature = featureOptional.get();
            feature.removeActor(actorId);
            featureFlagRepository.save(feature);
            System.out.println("Actor " + actorId + " removed from feature " + featureName);
        }
    }

    public Map<String, Object> getFeatureStatus(String featureName) {
        Optional<FeatureFlag> featureOptional = featureFlagRepository.findByFeatureName(featureName);
        
        Map<String, Object> result = new HashMap<>();
        result.put("name", featureName);
        
        if (featureOptional.isPresent()) {
            FeatureFlag feature = featureOptional.get();
            result.put("enabled", feature.isBooleanEnabled());
            result.put("percentage", feature.getPercentageOfActors());
            result.put("actors", String.join(",", feature.getActors())); // Convert to comma-separated string
            result.put("exists", true);
        } else {
            result.put("enabled", false);
            result.put("percentage", 0);
            result.put("actors", "");
            result.put("exists", false);
        }
        
        return result;
    }

    public List<Map<String, Object>> getAllFeatures() {
        List<FeatureFlag> features = featureFlagRepository.findAll();
        
        return features.stream()
                .map(feature -> {
                    Map<String, Object> featureMap = new HashMap<>();
                    featureMap.put("name", feature.getFeatureName());
                    featureMap.put("enabled", feature.isBooleanEnabled());
                    featureMap.put("percentage", feature.getPercentageOfActors());
                    featureMap.put("actors", feature.getActors() != null ? 
                        String.join(",", feature.getActors()) : ""); // Convert to comma-separated string
                    featureMap.put("id", feature.getId());
                    return featureMap;
                })
                .collect(Collectors.toList());
    }

    public void deleteFeature(String featureName) {
        featureFlagRepository.deleteByFeatureName(featureName);
        System.out.println("Feature " + featureName + " deleted");
    }

    private FeatureFlag getOrCreateFeature(String featureName) {
        Optional<FeatureFlag> featureOptional = featureFlagRepository.findByFeatureName(featureName);
        
        if (featureOptional.isPresent()) {
            return featureOptional.get();
        } else {
            FeatureFlag newFeature = new FeatureFlag(featureName);
            newFeature.setBooleanEnabled(false);
            newFeature.setPercentageOfActors(0);
            newFeature.setActors(new ArrayList<>());
            return featureFlagRepository.save(newFeature);
        }
    }

    public boolean featureExists(String featureName) {
        return featureFlagRepository.existsByFeatureName(featureName);
    }

    public void enableFeatureForSingleUser(String featureName, String actorId) {
        FeatureFlag feature = getOrCreateFeature(featureName);
        feature.setBooleanEnabled(false);
        feature.setPercentageOfActors(0);

        feature.getActors().clear();

        feature.addActor(actorId);

        featureFlagRepository.save(feature);
        System.out.println("Feature " + featureName + " enabled only for user " + actorId);
    }
}