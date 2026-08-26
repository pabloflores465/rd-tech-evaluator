package com.bytesw.tyu.techevaluator.strategy;

import com.bytesw.tyu.techevaluator.domain.Technology;

import java.util.List;

public interface FilterStrategy {
    List<Technology> filter(List<Technology> technologies);
}
