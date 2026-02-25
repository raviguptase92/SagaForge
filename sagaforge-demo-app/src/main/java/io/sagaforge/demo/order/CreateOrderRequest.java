package io.sagaforge.demo.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to create a new order and start the order-processing saga")
public class CreateOrderRequest {

    @Schema(description = "Customer identifier", example = "C1", requiredMode = Schema.RequiredMode.REQUIRED)
    private String customerId;

    @Schema(description = "Order line items", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<OrderCreated.OrderItem> items;

    @Schema(description = "Total order amount", example = "20.00", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal totalAmount;
}
