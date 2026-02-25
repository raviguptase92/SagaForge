package io.sagaforge.demo.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response when an order saga is started")
public class CreateOrderResponse {

    @Schema(description = "Unique saga instance identifier for tracking", example = "550e8400-e29b-41d4-a716-446655440000")
    private String sagaId;

    @Schema(description = "Current saga status", example = "STARTED")
    private String status;
}
