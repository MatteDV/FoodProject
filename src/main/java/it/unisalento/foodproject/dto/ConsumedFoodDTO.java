package it.unisalento.foodproject.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;

public class ConsumedFoodDTO {

    private String id;
    private String userId;
    private String foodId;
    
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate consumptionDate;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime consumptionTime;
    
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getUserId() {
        return userId;
    }
    public void setUserId(String userId) {
        this.userId = userId;
    }
    public String getFoodId() {
        return foodId;
    }
    public void setFoodId(String foodId) {
        this.foodId = foodId;
    }
    public LocalDate getConsumptionDate() {
        return consumptionDate;
    }
    public void setConsumptionDate(LocalDate consumptionDate) {
        this.consumptionDate = consumptionDate;
    }
    
    public LocalTime getConsumptionTime() {
        return consumptionTime;
    }

    public void setConsumptionTime(LocalTime consumptionTime) {
        this.consumptionTime = consumptionTime;
    }
    
}
