package com.bytesw.tyu.techevaluator.strategy;

import com.bytesw.tyu.techevaluator.domain.Technology;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public final class PassThroughFilterStrategy implements FilterStrategy {
    @Override
    public List<Technology> filter(List<Technology> technologies) {
        return List.copyOf(technologies);
    }
}
