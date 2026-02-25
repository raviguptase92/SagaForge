package io.sagaforge.demo.order;

import io.sagaforge.orchestrator.SagaOrchestrator;
import io.sagaforge.orchestrator.SagaRegistry;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST API for the Order Processing demo. POST /orders starts the order saga.
 * Mirrors the flow in Create_Order_Saga_Orchestration (Order Service → Create Order Saga).
 */
@RestController
@RequestMapping("/orders")
@Tag(name = "Orders", description = "Order processing saga API: create orders and query saga status")
public class OrderController {

    private final SagaOrchestrator orchestrator;

    public OrderController(SagaOrchestrator orchestrator, SagaRegistry registry) {
        this.orchestrator = orchestrator;
        registry.get(OrderSaga.SAGA_TYPE).orElseThrow();
    }

    @PostMapping
    @Operation(summary = "Create order", description = "Starts the order-processing saga (Order Created → Payment Reserved → Inventory Reserved → Shipment Scheduled → Confirmation Sent). Returns saga ID for tracking.")
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "Saga started successfully",
                    content = @Content(schema = @Schema(implementation = CreateOrderResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<CreateOrderResponse> createOrder(
            @RequestBody CreateOrderRequest request,
            @Parameter(description = "Optional correlation ID for distributed tracing")
            @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId) {
        String sagaId = orchestrator.startSaga(OrderSaga.SAGA_TYPE, correlationId, request);
        return ResponseEntity.accepted()
                .body(new CreateOrderResponse(sagaId, "STARTED"));
    }

    @GetMapping("/saga/{sagaId}")
    @Operation(summary = "Get saga status", description = "Returns the current status for an order saga instance by its saga ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Saga status retrieved",
                    content = @Content(schema = @Schema(implementation = SagaStatusResponse.class))),
            @ApiResponse(responseCode = "404", description = "Saga not found")
    })
    public ResponseEntity<SagaStatusResponse> getSagaStatus(
            @Parameter(description = "Saga instance identifier", required = true)
            @PathVariable String sagaId) {
        return ResponseEntity.ok(new SagaStatusResponse(sagaId,
                "Use sagaforge-observability SagaStatusApi for full status"));
    }
}
