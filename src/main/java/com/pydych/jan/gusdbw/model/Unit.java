package com.pydych.jan.gusdbw.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Unit {
    @JsonProperty("id-sposob-prezentacji-miara")
    private int id;
    
    @JsonProperty("nazwa")
    private String name;
    
    @JsonProperty("nazwa-jednostki")
    private String unitName;
    
    @JsonProperty("oznaczenie-jednostki")
    private String unitSymbol;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getUnitName() { return unitName; }
    public void setUnitName(String unitName) { this.unitName = unitName; }
    
    public String getUnitSymbol() { return unitSymbol; }
    public void setUnitSymbol(String unitSymbol) { this.unitSymbol = unitSymbol; }
    
    @Override
    public String toString() {
        return name + (unitSymbol != null ? " (" + unitSymbol + ")" : "");
    }
}
