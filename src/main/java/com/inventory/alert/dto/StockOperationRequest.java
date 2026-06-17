package com.inventory.alert.dto;

import lombok.Data;

@Data
public class StockOperationRequest {
    private Long warehouseId;
    private Long skuId;
    private Integer quantity;
}
