package com.inventory.alert.dto;

import lombok.Data;

@Data
public class WebhookConfigRequest {
    private String url;
    private String description;
    private Boolean isActive;
}
