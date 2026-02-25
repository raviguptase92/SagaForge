package io.sagaforge.demo;

import io.sagaforge.core.saga.Saga;
import io.sagaforge.demo.order.OrderSaga;
import io.sagaforge.orchestrator.SagaOrchestrator;
import io.sagaforge.orchestrator.SagaRegistry;
import io.sagaforge.storage.InMemorySagaStateStore;
import io.sagaforge.storage.SagaStateStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemoConfig {

    @Bean
    public SagaStateStore sagaStateStore() {
        return new InMemorySagaStateStore();
    }

    @Bean
    public SagaRegistry sagaRegistry(Saga orderSaga) {
        SagaRegistry registry = new SagaRegistry();
        registry.register(orderSaga);
        return registry;
    }

    @Bean
    public SagaOrchestrator sagaOrchestrator(SagaStateStore store, SagaRegistry registry) {
        return new SagaOrchestrator(store, registry);
    }
}
