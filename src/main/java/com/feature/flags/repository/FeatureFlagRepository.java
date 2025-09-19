package com.feature.flags.repository;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import com.feature.flags.model.FeatureFlag;

@Repository
public interface FeatureFlagRepository extends MongoRepository<FeatureFlag, String> {
    
    @Query("{'featureName': ?0}")
    Optional<FeatureFlag> findByFeatureName(String featureName);
    
    @Query(value = "{'featureName': ?0}", delete = true)
    void deleteByFeatureName(String featureName);
    
    boolean existsByFeatureName(String featureName);
}