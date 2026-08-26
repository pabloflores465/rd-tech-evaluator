package com.bytesw.tyu.techevaluator.strategy;

import com.bytesw.tyu.techevaluator.domain.TechType;
import com.bytesw.tyu.techevaluator.domain.Technology;

import java.util.List;
import java.util.Objects;

public final class TypeFilterStrategy implements FilterStrategy {
    private final TechType type;

    public TypeFilterStrategy(TechType type) {
        this.type = Objects.requireNonNull(type);
    }

    @Override
    public List<Technology> filter(List<Technology> technologies) {
        return technologies.stream()
                .filter(technology -> technology.getType() == type)
                .toList();
    }
}
