package com.pydych.jan.gusdbw.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Variable {
    private int id;
    
    @JsonProperty("nazwa")
    private String name;
    
    @JsonProperty("id-zmienna")
    private int variableId;
    
    @JsonProperty("nazwa-zmienna")
    private String variableName;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public int getVariableId() { return variableId; }
    public void setVariableId(int variableId) { this.variableId = variableId; }
    
    public String getVariableName() { return variableName; }
    public void setVariableName(String variableName) { this.variableName = variableName; }
    
    @Override
    public String toString() { return variableName != null ? variableName.replaceAll("<[^>]*>", "").trim() : name; }
}
