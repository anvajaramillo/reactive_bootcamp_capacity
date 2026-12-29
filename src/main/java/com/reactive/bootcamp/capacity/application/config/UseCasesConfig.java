package com.reactive.bootcamp.capacity.application.config;

import com.reactive.bootcamp.capacity.domain.api.CapacityBootcampServicePort;
import com.reactive.bootcamp.capacity.domain.api.CapacityServicePort;
import com.reactive.bootcamp.capacity.domain.spi.CapacityBootcampPersistencePort;
import com.reactive.bootcamp.capacity.domain.spi.CapacityPersistencePort;
import com.reactive.bootcamp.capacity.domain.spi.TechnologyGateway;
import com.reactive.bootcamp.capacity.domain.usecase.CapacityBootcampUseCase;
import com.reactive.bootcamp.capacity.domain.usecase.CapacityUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCasesConfig {

    @Bean
    public CapacityServicePort capacityServicePort(CapacityPersistencePort capacityPersistencePort,
                                                   TechnologyGateway technologyGateway) {
        return new CapacityUseCase(capacityPersistencePort, technologyGateway);
    }

    @Bean
    public CapacityBootcampServicePort capacityBootcampServicePort(
            CapacityServicePort capacityServicePort,
            CapacityBootcampPersistencePort capacityBootcampPersistencePort,
            TechnologyGateway technologyGateway) {
        return new CapacityBootcampUseCase(capacityServicePort, capacityBootcampPersistencePort, technologyGateway);
    }
}