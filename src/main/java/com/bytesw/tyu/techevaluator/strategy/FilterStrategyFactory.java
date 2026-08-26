package com.bytesw.tyu.techevaluator.strategy;

import com.bytesw.tyu.techevaluator.domain.TechStatus;
import com.bytesw.tyu.techevaluator.domain.TechType;
import com.bytesw.tyu.techevaluator.exception.CustomException;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class FilterStrategyFactory {
    public FilterStrategy create(String strategy, String value) {
        if (strategy == null || strategy.isBlank() || value == null || value.isBlank()) {
            throw new CustomException("Both strategy and value query parameters are required");
        }

        try {
            return switch (strategy.trim().toLowerCase(Locale.ROOT)) {
                case "status" -> new StatusFilterStrategy(
                        TechStatus.valueOf(value.trim().toUpperCase(Locale.ROOT)));
                case "cost" -> new CostFilterStrategy(Double.parseDouble(value.trim()));
                case "type" -> new TypeFilterStrategy(
                        TechType.valueOf(value.trim().toUpperCase(Locale.ROOT)));
                default -> throw new CustomException(
                        "Unknown filter strategy. Use status, cost, or type");
            };
        } catch (IllegalArgumentException exception) {
            throw new CustomException("Invalid value '" + value + "' for strategy '" + strategy + "'");
        }
    }
}
