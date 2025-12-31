package com.pydych.jan.gusdbw.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Period {
    @JsonProperty("id-okres")
    private int id;
    
    @JsonProperty("symbol")
    private String symbol;
    
    @JsonProperty("opis")
    private String description;
    
    @JsonProperty("id-czestotliwosc")
    private int frequencyId;
    
    @JsonProperty("nazwa-czestotliwosc")
    private String frequencyName;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public int getFrequencyId() { return frequencyId; }
    public void setFrequencyId(int frequencyId) { this.frequencyId = frequencyId; }
    
    public String getFrequencyName() { return frequencyName; }
    public void setFrequencyName(String frequencyName) { this.frequencyName = frequencyName; }
    
    @Override
    public String toString() {
        return description + " (" + id + ")";
    }
}
