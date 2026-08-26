package com.bytesw.tyu.techevaluator.repository;

import com.bytesw.tyu.techevaluator.domain.Technology;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class InMemoryTechnologyRepository implements TechnologyRepository<Technology> {
    private final Map<Long, Technology> technologies = new LinkedHashMap<>();

    @Override
    public synchronized void save(Technology technology) {
        technologies.put(technology.getId(), technology);
    }

    @Override
    public synchronized Optional<Technology> findById(Long id) {
        return Optional.ofNullable(technologies.get(id));
    }

    @Override
    public synchronized List<Technology> findAll() {
        return new ArrayList<>(technologies.values());
    }

    @Override
    public synchronized void deleteById(Long id) {
        technologies.remove(id);
    }
}
