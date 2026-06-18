package com.inventory.alert.dto;

import lombok.Data;

@Data
public class StockTransferRequest {
    private Long sourceWarehouseId;
    private Long targetWarehouseId;
    private Long skuId;
    private Integer quantity;
}
