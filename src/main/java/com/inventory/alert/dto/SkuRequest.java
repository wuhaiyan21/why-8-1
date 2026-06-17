package com.inventory.alert.dto;

import lombok.Data;

@Data
public class SkuRequest {
    private String skuCode;
    private String name;
    private String description;
}
