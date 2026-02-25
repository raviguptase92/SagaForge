package io.sagaforge.demo.order;

import io.sagaforge.core.context.ExecutionContext;
import io.sagaforge.core.saga.Compensation;
import io.sagaforge.core.saga.Saga;
import io.sagaforge.core.saga.Step;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Order Processing Saga: Order Created → Payment Reserved → Inventory Reserved
 * → Shipment Scheduled → Confirmation Sent. Supports failure scenarios (payment fail,
 * inventory fail, shipment timeout) with compensation. See Create_Order_Saga_Orchestration diagram.
 */
@Component
public class OrderSaga implements Saga {

    public static final String SAGA_TYPE = "order-processing";

    private final Step createOrderStep;
    private final Step reservePaymentStep;
    private final Step reserveInventoryStep;
    private final Step scheduleShipmentStep;
    private final Step sendConfirmationStep;

    public OrderSaga(OrderSteps orderSteps) {
        this.createOrderStep = orderSteps.createOrderStep();
        this.reservePaymentStep = orderSteps.reservePaymentStep();
        this.reserveInventoryStep = orderSteps.reserveInventoryStep();
        this.scheduleShipmentStep = orderSteps.scheduleShipmentStep();
        this.sendConfirmationStep = orderSteps.sendConfirmationStep();
    }

    @Override
    public String getSagaType() {
        return SAGA_TYPE;
    }

    @Override
    public List<Step> getSteps() {
        return List.of(
                createOrderStep,
                reservePaymentStep,
                reserveInventoryStep,
                scheduleShipmentStep,
                sendConfirmationStep
        );
    }

    @Override
    public long getTimeoutMs() {
        return 60_000;
    }

    @Override
    public void onCompleted(ExecutionContext context) {
        // Optional: emit OrderCompleted event, update dashboard
    }

    @Override
    public void onCompensating(ExecutionContext context) {
        // Optional: emit SagaCompensating event for observability
    }
}
