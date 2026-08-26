package com.bytesw.tyu.techevaluator.exception;

public class TechnologyNotFoundException extends RuntimeException {
    public TechnologyNotFoundException(Long id) {
        super("Technology with id " + id + " was not found");
    }
}
