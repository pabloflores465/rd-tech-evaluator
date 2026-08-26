package com.bytesw.tyu.techevaluator.strategy;

import com.bytesw.tyu.techevaluator.domain.Technology;

import java.util.List;

public final class CostFilterStrategy implements FilterStrategy {
    private final double minimumCost;

    public CostFilterStrategy(double minimumCost) {
        if (minimumCost < 0) {
            throw new IllegalArgumentException("Minimum cost cannot be negative");
        }
        this.minimumCost = minimumCost;
    }

    @Override
    public List<Technology> filter(List<Technology> technologies) {
        return technologies.stream()
                .filter(technology -> technology.getEvaluationCost() >= minimumCost)
                .toList();
    }
}
