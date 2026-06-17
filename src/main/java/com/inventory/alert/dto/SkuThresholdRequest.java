package com.inventory.alert.dto;

import lombok.Data;

@Data
public class SkuThresholdRequest {
    private Long warehouseId;
    private Long skuId;
    private Integer minThreshold;
    private Integer leadTimeDays;
}
