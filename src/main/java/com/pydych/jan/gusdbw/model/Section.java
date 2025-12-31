package com.pydych.jan.gusdbw.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Section {
    @JsonProperty("id-przekroj")
    private int id;
    
    @JsonProperty("nazwa-przekroj")
    private String name;
    
    @JsonProperty("szereg-czasowy")
    private String timeRange;
    
    @JsonProperty("id-czestotliwosc")
    private int frequencyId;
    
    @JsonProperty("nazwa-czestotliwosc")
    private String frequencyName;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getTimeRange() { return timeRange; }
    public void setTimeRange(String timeRange) { this.timeRange = timeRange; }
    
    public int getFrequencyId() { return frequencyId; }
    public void setFrequencyId(int frequencyId) { this.frequencyId = frequencyId; }
    
    public String getFrequencyName() { return frequencyName; }
    public void setFrequencyName(String frequencyName) { this.frequencyName = frequencyName; }
    
    @Override
    public String toString() {
        return name + " (" + frequencyName + ", " + timeRange + ")";
    }
}
