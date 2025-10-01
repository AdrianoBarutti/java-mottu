package com.mottu.app.dtos.responses;

import com.mottu.app.entities.Category;
import com.mottu.app.entities.DelayPenalty;

import java.util.List;

public record CategoryResponse(
        Long id,
        String name,
        String description,
        List<DelayPenalty> delayPenalties
) {
    public CategoryResponse(Category category) {
        this(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getDelayPenalties()
        );
    }
}
