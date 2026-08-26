package com.bytesw.tyu.techevaluator.dto;

import com.bytesw.tyu.techevaluator.domain.TechStatus;
import com.bytesw.tyu.techevaluator.domain.TechType;
import com.bytesw.tyu.techevaluator.domain.Technology;

public record TechnologyResponseDTO(
        Long id,
        String name,
        String description,
        TechType type,
        TechStatus status,
        double evaluationCost,
        boolean productionReady,
        String summary) {

    public static TechnologyResponseDTO from(Technology technology) {
        return new TechnologyResponseDTO(
                technology.getId(),
                technology.getName(),
                technology.getDescription(),
                technology.getType(),
                technology.getStatus(),
                technology.getEvaluationCost(),
                technology.isProductionReady(),
                technology.getSummary());
    }
}
