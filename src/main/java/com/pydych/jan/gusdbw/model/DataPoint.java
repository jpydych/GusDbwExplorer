package com.pydych.jan.gusdbw.model;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.HashMap;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DataPoint {
    @JsonProperty("rownumber")
    private long rowNumber;

    @JsonProperty("id-zmienna")
    private int variableId;
    
    @JsonProperty("id-przekroj")
    private int sectionId;
    
    @JsonProperty("id-rok")
    private int year; // sometimes id-daty
    
    @JsonProperty("id-daty")
    private int dateId;
    
    @JsonProperty("id-okres")
    private int periodId;
    
    @JsonProperty("id-sposob-prezentacji-miara")
    private int measureUnitId;
    
    @JsonProperty("wartosc")
    private Double value;
    
    private Map<String, Object> dimensions = new HashMap<>();

    @JsonAnySetter
    public void addDimension(String key, Object value) {
        dimensions.put(key, value);
    }
    
    public long getRowNumber() { return rowNumber; }
    public void setRowNumber(long rowNumber) { this.rowNumber = rowNumber; }
    
    public int getVariableId() { return variableId; }
    public void setVariableId(int variableId) { this.variableId = variableId; }
    
    public int getSectionId() { return sectionId; }
    public void setSectionId(int sectionId) { this.sectionId = sectionId; }
    
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    
    public int getDateId() { return dateId; }
    public void setDateId(int dateId) { this.dateId = dateId; }
    
    public int getPeriodId() { return periodId; }
    public void setPeriodId(int periodId) { this.periodId = periodId; }
    
    public int getMeasureUnitId() { return measureUnitId; }
    public void setMeasureUnitId(int measureUnitId) { this.measureUnitId = measureUnitId; }
    
    public Double getValue() { return value; }
    public void setValue(Double value) { this.value = value; }
    
    public Map<String, Object> getDimensions() { return dimensions; }
}
