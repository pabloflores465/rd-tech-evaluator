package com.bytesw.tyu.techevaluator.domain;

import com.bytesw.tyu.techevaluator.exception.CustomException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TechnologyDomainTest {
    @Test
    void buildsAnInternalTechnologyAndFormatsItsSummary() {
        InternalTechnology technology = new InternalTechnology.Builder()
                .id(1L)
                .name("Auth Service")
                .type(TechType.FRAMEWORK)
                .status(TechStatus.ADOPTED)
                .evaluationCost(40.0)
                .teamOwner("Backend Core")
                .build();

        assertThat(technology.isProductionReady()).isTrue();
        assertThat(technology.getSummary())
                .isEqualTo("[INTERNAL] Auth Service | owner: Backend Core | ADOPTED");
    }

    @Test
    void buildsAnExternalTechnologyAndFormatsItsSummary() {
        ExternalTechnology technology = new ExternalTechnology.Builder()
                .id(2L)
                .name("Apache Kafka")
                .type(TechType.PLATFORM)
                .status(TechStatus.EVALUATING)
                .evaluationCost(80.0)
                .vendor("Apache Foundation")
                .licenseType("Apache 2.0")
                .build();

        assertThat(technology.isProductionReady()).isFalse();
        assertThat(technology.getSummary())
                .isEqualTo("[EXTERNAL] Apache Kafka | vendor: Apache Foundation | license: Apache 2.0 | EVALUATING");
    }

    @Test
    void rejectsABlankName() {
        assertThatThrownBy(() -> validInternalBuilder().name("  ").build())
                .isInstanceOf(CustomException.class)
                .hasMessage("The name field is required");
    }

    @Test
    void rejectsANegativeEvaluationCost() {
        assertThatThrownBy(() -> validInternalBuilder().evaluationCost(-0.1).build())
                .isInstanceOf(CustomException.class)
                .hasMessage("Evaluation cost cannot be negative");
    }

    @Test
    void rejectsAMissingRequiredBuilderField() {
        assertThatThrownBy(() -> validInternalBuilder().teamOwner(null).build())
                .isInstanceOf(CustomException.class)
                .hasMessage("The teamOwner field is required");
    }

    private InternalTechnology.Builder validInternalBuilder() {
        return new InternalTechnology.Builder()
                .id(1L)
                .name("Auth Service")
                .type(TechType.FRAMEWORK)
                .status(TechStatus.ADOPTED)
                .evaluationCost(40.0)
                .teamOwner("Backend Core");
    }
}
