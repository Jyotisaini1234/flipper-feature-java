package com.feature.flags.model;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Document(collection = "feature_flags")
public class FeatureFlag {
    
    @Id
    private String id;
    
    @Field("feature_name")
    private String featureName;
    
    @Field("boolean_enabled")
    private boolean booleanEnabled = false;
    
    @Field("percentage_of_actors")
    private Integer percentageOfActors = 0;
    
    @Field("actors")
    private List<String> actors = new ArrayList<>();
    
    public FeatureFlag() {}
    
    public FeatureFlag(String featureName) {
        this.featureName = featureName;
    }
    
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getFeatureName() {
        return featureName;
    }
    
    public void setFeatureName(String featureName) {
        this.featureName = featureName;
    }
    
    public boolean isBooleanEnabled() {
        return booleanEnabled;
    }
    
    public void setBooleanEnabled(boolean booleanEnabled) {
        this.booleanEnabled = booleanEnabled;
    }
    
    public Integer getPercentageOfActors() {
        return percentageOfActors;
    }
    
    public void setPercentageOfActors(Integer percentageOfActors) {
        this.percentageOfActors = percentageOfActors;
    }
    
    public List<String> getActors() {
        return actors;
    }
    
    public void setActors(List<String> actors) {
        this.actors = actors;
    }
    
    public void addActor(String actorId) {
        if (this.actors == null) {
            this.actors = new ArrayList<>();
        }
        if (!this.actors.contains(actorId)) {
            this.actors.add(actorId);
        }
    }
    
    public void removeActor(String actorId) {
        if (this.actors != null) {
            this.actors.remove(actorId);
        }
    }
}