package com.inventory.alert.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AlertCountByWarehouse {
    private Long warehouseId;
    private String warehouseName;
    private Long alertCount;
}
