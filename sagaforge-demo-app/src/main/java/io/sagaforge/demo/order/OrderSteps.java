package io.sagaforge.demo.order;

import io.sagaforge.core.context.ExecutionContext;
import io.sagaforge.core.saga.Compensation;
import io.sagaforge.core.saga.Step;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Optional;

/**
 * Defines steps for the Order saga. Each step can simulate success/failure for demo.
 * Compensation reverses reserved payment and inventory on failure.
 */
@Configuration
public class OrderSteps {

    @Bean
    public Step createOrderStep() {
        return new Step() {
            @Override
            public String getStepId() { return "create-order"; }

            @Override
            public Object execute(ExecutionContext context) {
                Object payload = context.getPayload();
                if (payload instanceof CreateOrderRequest req) {
                    OrderCreated order = new OrderCreated(
                            "ORD-" + System.currentTimeMillis(),
                            req.getCustomerId(),
                            req.getItems(),
                            req.getTotalAmount()
                    );
                    context.putStepResult("create-order", order);
                    return order;
                }
                throw new IllegalStateException("Payload must be CreateOrderRequest");
            }

            @Override
            public Optional<Compensation> getCompensation() {
                return Optional.of(ctx -> {
                    // Cancel order in store (e.g. delete or mark CANCELLED)
                });
            }
        };
    }

    @Bean
    public Step reservePaymentStep() {
        return new Step() {
            @Override
            public String getStepId() { return "reserve-payment"; }

            @Override
            public Object execute(ExecutionContext context) {
                // Simulate: can force failure for demo (e.g. via header or config)
                OrderCreated order = (OrderCreated) context.getStepResult("create-order").orElseThrow();
                return new PaymentReserved(order.getOrderId(), order.getTotalAmount(), "RESERVED");
            }

            @Override
            public Optional<Compensation> getCompensation() {
                return Optional.of(ctx -> {
                    // Release payment reservation (compensating transaction)
                });
            }
        };
    }

    @Bean
    public Step reserveInventoryStep() {
        return new Step() {
            @Override
            public String getStepId() { return "reserve-inventory"; }

            @Override
            public Object execute(ExecutionContext context) {
                OrderCreated order = (OrderCreated) context.getStepResult("create-order").orElseThrow();
                return new InventoryReserved(order.getOrderId(), true);
            }

            @Override
            public Optional<Compensation> getCompensation() {
                return Optional.of(ctx -> {
                    // Release inventory reservation
                });
            }
        };
    }

    @Bean
    public Step scheduleShipmentStep() {
        return new Step() {
            @Override
            public String getStepId() { return "schedule-shipment"; }

            @Override
            public long getStepTimeoutMs() { return 10_000; }

            @Override
            public Object execute(ExecutionContext context) {
                OrderCreated order = (OrderCreated) context.getStepResult("create-order").orElseThrow();
                return new ShipmentScheduled(order.getOrderId(), "TRACK-" + System.currentTimeMillis());
            }

            @Override
            public Optional<Compensation> getCompensation() {
                return Optional.of(ctx -> {
                    // Cancel shipment
                });
            }
        };
    }

    @Bean
    public Step sendConfirmationStep() {
        return new Step() {
            @Override
            public String getStepId() { return "send-confirmation"; }

            @Override
            public Object execute(ExecutionContext context) {
                OrderCreated order = (OrderCreated) context.getStepResult("create-order").orElseThrow();
                return new ConfirmationSent(order.getOrderId(), order.getCustomerId());
            }

            @Override
            public Optional<Compensation> getCompensation() { return Optional.empty(); }
        };
    }
}
