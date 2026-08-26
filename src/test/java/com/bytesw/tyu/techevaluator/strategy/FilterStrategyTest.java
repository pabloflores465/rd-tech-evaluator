package com.bytesw.tyu.techevaluator.strategy;

import com.bytesw.tyu.techevaluator.domain.ExternalTechnology;
import com.bytesw.tyu.techevaluator.domain.InternalTechnology;
import com.bytesw.tyu.techevaluator.domain.TechStatus;
import com.bytesw.tyu.techevaluator.domain.TechType;
import com.bytesw.tyu.techevaluator.domain.Technology;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FilterStrategyTest {
    private List<Technology> technologies;

    @BeforeEach
    void setUp() {
        technologies = List.of(
                new InternalTechnology.Builder()
                        .id(1L).name("Auth Service").type(TechType.FRAMEWORK)
                        .status(TechStatus.ADOPTED).evaluationCost(40.0)
                        .teamOwner("Backend Core").build(),
                new ExternalTechnology.Builder()
                        .id(2L).name("Apache Kafka").type(TechType.PLATFORM)
                        .status(TechStatus.EVALUATING).evaluationCost(80.0)
                        .vendor("Apache Foundation").licenseType("Apache 2.0").build());
    }

    @Test
    void filtersByStatus() {
        assertThat(new StatusFilterStrategy(TechStatus.ADOPTED).filter(technologies))
                .extracting(Technology::getName)
                .containsExactly("Auth Service");
    }

    @Test
    void filtersByMinimumCost() {
        assertThat(new CostFilterStrategy(50.0).filter(technologies))
                .extracting(Technology::getName)
                .containsExactly("Apache Kafka");
    }

    @Test
    void filtersByType() {
        assertThat(new TypeFilterStrategy(TechType.PLATFORM).filter(technologies))
                .extracting(Technology::getName)
                .containsExactly("Apache Kafka");
    }
}
