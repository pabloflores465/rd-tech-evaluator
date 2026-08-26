package com.bytesw.tyu.techevaluator.service;

import com.bytesw.tyu.techevaluator.domain.ExternalTechnology;
import com.bytesw.tyu.techevaluator.domain.InternalTechnology;
import com.bytesw.tyu.techevaluator.domain.TechStatus;
import com.bytesw.tyu.techevaluator.domain.TechType;
import com.bytesw.tyu.techevaluator.domain.Technology;
import com.bytesw.tyu.techevaluator.repository.InMemoryTechnologyRepository;
import com.bytesw.tyu.techevaluator.strategy.StatusFilterStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TechnologyServiceTest {
    private TechnologyService service;

    @BeforeEach
    void setUp() {
        InMemoryTechnologyRepository repository = new InMemoryTechnologyRepository();
        repository.save(internal(1L, "Zeta", TechType.FRAMEWORK, TechStatus.ADOPTED, 40.0));
        repository.save(internal(2L, "Alpha", TechType.TOOL, TechStatus.DISCARDED, 25.0));
        repository.save(external(3L, "Kafka", TechType.PLATFORM, TechStatus.EVALUATING, 80.0));
        repository.save(external(4L, "Resilience4j", TechType.FRAMEWORK, TechStatus.ADOPTED, 20.0));
        service = new TechnologyService(repository, new StatusFilterStrategy(TechStatus.ADOPTED));
    }

    @Test
    void appliesTheInjectedFilterAndSortsByName() {
        assertThat(service.applyFilter())
                .extracting(Technology::getName)
                .containsExactly("Resilience4j", "Zeta");
    }

    @Test
    void totalsEvaluationCostByType() {
        assertThat(service.getTotalCostByType())
                .containsEntry(TechType.FRAMEWORK, 60.0)
                .containsEntry(TechType.TOOL, 25.0)
                .containsEntry(TechType.PLATFORM, 80.0);
    }

    @Test
    void returnsProductionReadyTechnologiesByDescendingCost() {
        assertThat(service.getProductionReady())
                .extracting(Technology::getName)
                .containsExactly("Zeta", "Resilience4j");
    }

    @Test
    void getsPolymorphicSummariesWithoutTypeChecks() {
        assertThat(service.getSummaries())
                .anyMatch(summary -> summary.startsWith("[INTERNAL]"))
                .anyMatch(summary -> summary.startsWith("[EXTERNAL]"));
    }

    @Test
    void findsTheMostExpensiveTechnology() {
        assertThat(service.getMostExpensive())
                .get()
                .extracting(Technology::getName)
                .isEqualTo("Kafka");
    }

    @Test
    void countsTechnologiesByStatus() {
        assertThat(service.countByStatus())
                .containsEntry(TechStatus.ADOPTED, 2L)
                .containsEntry(TechStatus.EVALUATING, 1L)
                .containsEntry(TechStatus.DISCARDED, 1L);
    }

    @Test
    void createsTheEvaluationReport() {
        assertThat(service.getEvaluationReport())
                .isEqualTo("Technologies: 4 | Total evaluation cost: 165.00 hours | "
                        + "Production ready: 2 | Discarded: 1");
    }

    private InternalTechnology internal(
            Long id,
            String name,
            TechType type,
            TechStatus status,
            double cost) {
        return new InternalTechnology.Builder()
                .id(id).name(name).type(type).status(status).evaluationCost(cost)
                .teamOwner("Backend Core").build();
    }

    private ExternalTechnology external(
            Long id,
            String name,
            TechType type,
            TechStatus status,
            double cost) {
        return new ExternalTechnology.Builder()
                .id(id).name(name).type(type).status(status).evaluationCost(cost)
                .vendor("Community").licenseType("MIT").build();
    }
}
