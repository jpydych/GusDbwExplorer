package com.pydych.jan.gusdbw.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class VariableMeta {
    @JsonProperty("id-zmienna")
    private int variableId;
    
    @JsonProperty("nazwa")
    private String name;
    
    @JsonProperty("przekroje")
    private List<Section> sections;

    public int getVariableId() { return variableId; }
    public void setVariableId(int variableId) { this.variableId = variableId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public List<Section> getSections() { return sections; }
    public void setSections(List<Section> sections) { this.sections = sections; }
}
