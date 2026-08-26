package com.bytesw.tyu.techevaluator.config;

import com.bytesw.tyu.techevaluator.domain.ExternalTechnology;
import com.bytesw.tyu.techevaluator.domain.InternalTechnology;
import com.bytesw.tyu.techevaluator.domain.TechStatus;
import com.bytesw.tyu.techevaluator.domain.TechType;
import com.bytesw.tyu.techevaluator.domain.Technology;
import com.bytesw.tyu.techevaluator.repository.TechnologyRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SampleDataConfiguration {
    @Bean
    CommandLineRunner loadSampleTechnologies(TechnologyRepository<Technology> repository) {
        return arguments -> {
            repository.save(new InternalTechnology.Builder()
                    .id(1L)
                    .name("Auth Service")
                    .description("Internal OAuth2 authentication service")
                    .type(TechType.FRAMEWORK)
                    .status(TechStatus.ADOPTED)
                    .evaluationCost(40.0)
                    .teamOwner("Backend Core")
                    .build());

            repository.save(new InternalTechnology.Builder()
                    .id(2L)
                    .name("Load Balancer")
                    .type(TechType.TOOL)
                    .status(TechStatus.EVALUATING)
                    .evaluationCost(25.0)
                    .teamOwner("Backend Core")
                    .build());

            repository.save(new InternalTechnology.Builder()
                    .id(3L)
                    .name("Cache Layer")
                    .type(TechType.LIBRARY)
                    .status(TechStatus.DISCARDED)
                    .evaluationCost(15.0)
                    .teamOwner("Backend Core")
                    .build());

            repository.save(new ExternalTechnology.Builder()
                    .id(4L)
                    .name("Apache Kafka")
                    .type(TechType.PLATFORM)
                    .status(TechStatus.EVALUATING)
                    .evaluationCost(80.0)
                    .vendor("Apache Foundation")
                    .licenseType("Apache 2.0")
                    .build());

            repository.save(new ExternalTechnology.Builder()
                    .id(5L)
                    .name("Resilience4j")
                    .type(TechType.LIBRARY)
                    .status(TechStatus.ADOPTED)
                    .evaluationCost(20.0)
                    .vendor("resilience4j.io")
                    .licenseType("Apache 2.0")
                    .build());

            repository.save(new ExternalTechnology.Builder()
                    .id(6L)
                    .name("Smartcore")
                    .type(TechType.TOOL)
                    .status(TechStatus.ON_HOLD)
                    .evaluationCost(60.0)
                    .vendor("Devel Inc.")
                    .licenseType("Commercial")
                    .build());
        };
    }
}
