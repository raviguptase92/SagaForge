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
@Schema(description = "Order created in the first saga step (internal)")
public class OrderCreated {
    private String orderId;
    private String customerId;
    private List<OrderItem> items;
    private BigDecimal totalAmount;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Order line item")
    public static class OrderItem {
        @Schema(description = "Product identifier", example = "P1")
        private String productId;
        @Schema(description = "Quantity", example = "2")
        private int quantity;
        @Schema(description = "Unit price", example = "10.00")
        private BigDecimal unitPrice;
    }
}
