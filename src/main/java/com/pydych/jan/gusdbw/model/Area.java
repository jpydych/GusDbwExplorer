package com.pydych.jan.gusdbw.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Area {
    private int id;
    
    @JsonProperty("nazwa")
    private String name;
    
    @JsonProperty("id-nadrzedny-element")
    private Integer parentId;
    
    @JsonProperty("id-poziom")
    private int levelId;
    
    @JsonProperty("nazwa-poziom")
    private String levelName;
    
    @JsonProperty("czy-zmienne")
    private boolean hasVariables;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public Integer getParentId() { return parentId; }
    public void setParentId(Integer parentId) { this.parentId = parentId; }
    
    public boolean isHasVariables() { return hasVariables; }
    public void setHasVariables(boolean hasVariables) { this.hasVariables = hasVariables; }
    
    @Override
    public String toString() { return name; }
}
