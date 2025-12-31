package com.pydych.jan.gusdbw.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SectionPosition {
    @JsonProperty("id-przekroj")
    private int sectionId;
    
    @JsonProperty("id-wymiar")
    private int dimensionId;
    
    @JsonProperty("nazwa-wymiar")
    private String dimensionName;
    
    @JsonProperty("id-pozycja")
    private long positionId;
    
    @JsonProperty("nazwa-pozycja")
    private String positionName;

    public int getSectionId() { return sectionId; }
    public void setSectionId(int sectionId) { this.sectionId = sectionId; }
    
    public int getDimensionId() { return dimensionId; }
    public void setDimensionId(int dimensionId) { this.dimensionId = dimensionId; }
    
    public String getDimensionName() { return dimensionName; }
    public void setDimensionName(String dimensionName) { this.dimensionName = dimensionName; }
    
    public long getPositionId() { return positionId; }
    public void setPositionId(long positionId) { this.positionId = positionId; }
    
    public String getPositionName() { return positionName; }
    public void setPositionName(String positionName) { this.positionName = positionName; }
}
