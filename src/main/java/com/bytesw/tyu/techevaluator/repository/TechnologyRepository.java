package com.bytesw.tyu.techevaluator.repository;

import com.bytesw.tyu.techevaluator.domain.Technology;

import java.util.List;
import java.util.Optional;

public interface TechnologyRepository<T extends Technology> {
    void save(T technology);

    Optional<T> findById(Long id);

    List<T> findAll();

    void deleteById(Long id);
}
