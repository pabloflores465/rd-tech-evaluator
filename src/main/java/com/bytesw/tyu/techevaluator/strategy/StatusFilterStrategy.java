package com.bytesw.tyu.techevaluator.strategy;

import com.bytesw.tyu.techevaluator.domain.TechStatus;
import com.bytesw.tyu.techevaluator.domain.Technology;

import java.util.List;
import java.util.Objects;

public final class StatusFilterStrategy implements FilterStrategy {
    private final TechStatus status;

    public StatusFilterStrategy(TechStatus status) {
        this.status = Objects.requireNonNull(status);
    }

    @Override
    public List<Technology> filter(List<Technology> technologies) {
        return technologies.stream()
                .filter(technology -> technology.getStatus() == status)
                .toList();
    }
}
