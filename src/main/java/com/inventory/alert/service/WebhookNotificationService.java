package com.inventory.alert.service;

import com.inventory.alert.dto.AlertCountByWarehouse;
import com.inventory.alert.entity.InventoryAlert;
import com.inventory.alert.entity.WebhookConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WebhookNotificationService {

    private static final Logger logger = LoggerFactory.getLogger(WebhookNotificationService.class);

    @Autowired
    private WebhookConfigService webhookConfigService;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Async
    public void sendAlertNotification(InventoryAlert alert) {
        List<WebhookConfig> activeWebhooks = webhookConfigService.findActiveWebhooks();

        for (WebhookConfig webhook : activeWebhooks) {
            try {
                Map<String, Object> payload = new HashMap<>();
                payload.put("alertId", alert.getId());
                payload.put("warehouseId", alert.getWarehouseId());
                payload.put("warehouseName", alert.getWarehouseName());
                payload.put("skuId", alert.getSkuId());
                payload.put("skuCode", alert.getSkuCode());
                payload.put("currentQuantity", alert.getCurrentQuantity());
                payload.put("threshold", alert.getThreshold());
                payload.put("suggestedReplenishment", alert.getSuggestedReplenishment());
                payload.put("severity", alert.getSeverity());
                payload.put("severityDesc", alert.getSeverityDesc());
                payload.put("createdAt", alert.getCreatedAt());

                restTemplate.postForEntity(webhook.getUrl(), payload, String.class);
                logger.info("Webhook notification sent to {} for alert {}", webhook.getUrl(), alert.getId());
            } catch (Exception e) {
                logger.error("Failed to send webhook notification to {}: {}", webhook.getUrl(), e.getMessage());
            }
        }
    }

    @Async
    public void sendDailySummaryNotification(List<AlertCountByWarehouse> summary) {
        List<WebhookConfig> activeWebhooks = webhookConfigService.findActiveWebhooks();

        for (WebhookConfig webhook : activeWebhooks) {
            try {
                Map<String, Object> payload = new HashMap<>();
                payload.put("type", "DAILY_SUMMARY");
                payload.put("generatedAt", LocalDateTime.now());

                List<Map<String, Object>> warehouseSummaries = new ArrayList<>();
                for (AlertCountByWarehouse item : summary) {
                    Map<String, Object> warehouseData = new HashMap<>();
                    warehouseData.put("warehouseId", item.getWarehouseId());
                    warehouseData.put("warehouseName", item.getWarehouseName());
                    warehouseData.put("unresolvedAlertCount", item.getAlertCount());
                    warehouseSummaries.add(warehouseData);
                }
                payload.put("warehouseSummaries", warehouseSummaries);

                restTemplate.postForEntity(webhook.getUrl(), payload, String.class);
                logger.info("Daily summary webhook sent to {}", webhook.getUrl());
            } catch (Exception e) {
                logger.error("Failed to send daily summary webhook to {}: {}", webhook.getUrl(), e.getMessage());
            }
        }
    }
}
