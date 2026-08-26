package com.bytesw.tyu.techevaluator.dto;

import com.bytesw.tyu.techevaluator.domain.TechStatus;
import com.bytesw.tyu.techevaluator.domain.TechType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record TechnologyRequestDTO(
        @NotNull(message = "id is required") Long id,
        @NotBlank(message = "name is required") String name,
        String description,
        @NotNull(message = "type is required") TechType type,
        @NotNull(message = "status is required") TechStatus status,
        @NotNull(message = "evaluationCost is required")
        @PositiveOrZero(message = "evaluationCost cannot be negative") Double evaluationCost,
        String teamOwner,
        String vendor,
        String licenseType) {
}
