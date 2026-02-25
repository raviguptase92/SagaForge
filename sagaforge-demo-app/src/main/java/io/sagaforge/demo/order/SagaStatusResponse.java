package io.sagaforge.demo.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Saga status response")
public class SagaStatusResponse {

    @Schema(description = "Saga instance identifier")
    private String sagaId;

    @Schema(description = "Status message or instruction")
    private String message;
}
