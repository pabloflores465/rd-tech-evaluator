package com.bytesw.tyu.techevaluator.domain;

public interface Evaluable {
    String getSummary();

    boolean isProductionReady();

    TechStatus getStatus();
}
