package com.mottu.app.dtos.requests;

import java.util.List;

public class CategoryRequest {
    private String name;
    private String description;
    private List<DelayPenaltyRequest> delayPenalties;

    public CategoryRequest() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<DelayPenaltyRequest> getDelayPenalties() { return delayPenalties; }
    public void setDelayPenalties(List<DelayPenaltyRequest> delayPenalties) { this.delayPenalties = delayPenalties; }
}