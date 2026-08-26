package com.bytesw.tyu.techevaluator.service;

import com.bytesw.tyu.techevaluator.domain.TechStatus;
import com.bytesw.tyu.techevaluator.domain.TechType;
import com.bytesw.tyu.techevaluator.domain.Technology;
import com.bytesw.tyu.techevaluator.repository.TechnologyRepository;
import com.bytesw.tyu.techevaluator.strategy.FilterStrategy;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TechnologyService {
    private static final Comparator<Technology> BY_NAME =
            Comparator.comparing(Technology::getName, String.CASE_INSENSITIVE_ORDER);

    private final TechnologyRepository<Technology> repository;
    private final FilterStrategy filterStrategy;

    public TechnologyService(
            TechnologyRepository<Technology> repository,
            FilterStrategy filterStrategy) {
        this.repository = repository;
        this.filterStrategy = filterStrategy;
    }

    public List<Technology> findAll() {
        return repository.findAll().stream()
                .sorted(BY_NAME)
                .toList();
    }

    public Optional<Technology> findById(Long id) {
        return repository.findById(id);
    }

    public Technology save(Technology technology) {
        repository.save(technology);
        return technology;
    }

    public List<Technology> applyFilter() {
        return applyFilter(filterStrategy);
    }

    public List<Technology> applyFilter(FilterStrategy strategy) {
        return strategy.filter(repository.findAll()).stream()
                .sorted(BY_NAME)
                .toList();
    }

    public Map<TechType, Double> getTotalCostByType() {
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Technology::getType,
                        Collectors.summingDouble(Technology::getEvaluationCost)));
    }

    public List<Technology> getProductionReady() {
        return repository.findAll().stream()
                .filter(Technology::isProductionReady)
                .sorted(Comparator.comparingDouble(Technology::getEvaluationCost).reversed())
                .toList();
    }

    public List<String> getSummaries() {
        return repository.findAll().stream()
                .map(Technology::getSummary)
                .toList();
    }

    public Optional<Technology> getMostExpensive() {
        return repository.findAll().stream()
                .max(Comparator.comparingDouble(Technology::getEvaluationCost));
    }

    public Map<TechStatus, Long> countByStatus() {
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Technology::getStatus,
                        Collectors.counting()));
    }

    public String getEvaluationReport() {
        List<Technology> technologies = repository.findAll();
        double totalCost = technologies.stream()
                .mapToDouble(Technology::getEvaluationCost)
                .sum();
        long productionReady = technologies.stream()
                .filter(Technology::isProductionReady)
                .count();
        long discarded = technologies.stream()
                .filter(technology -> technology.getStatus() == TechStatus.DISCARDED)
                .count();

        return String.format(
                Locale.ROOT,
                "Technologies: %d | Total evaluation cost: %.2f hours | Production ready: %d | Discarded: %d",
                technologies.size(),
                totalCost,
                productionReady,
                discarded);
    }
}
