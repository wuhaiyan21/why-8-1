package com.inventory.alert.scheduler;

import com.inventory.alert.dto.AlertCountByWarehouse;
import com.inventory.alert.entity.Warehouse;
import com.inventory.alert.service.InventoryAlertService;
import com.inventory.alert.service.WarehouseService;
import com.inventory.alert.service.WebhookNotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class DailySummaryScheduler {

    private static final Logger logger = LoggerFactory.getLogger(DailySummaryScheduler.class);

    @Autowired
    private InventoryAlertService inventoryAlertService;

    @Autowired
    private WarehouseService warehouseService;

    @Autowired
    private WebhookNotificationService webhookNotificationService;

    @Scheduled(cron = "${inventory.daily-summary-cron:0 0 9 * * ?}")
    public void sendDailySummary() {
        logger.info("Starting daily summary task");
        try {
            Map<Long, Long> countMap = inventoryAlertService.countUnresolvedAlertsGroupByWarehouse();
            List<AlertCountByWarehouse> summary = new ArrayList<>();

            List<Warehouse> warehouses = warehouseService.findAll();
            for (Warehouse warehouse : warehouses) {
                Long count = countMap.getOrDefault(warehouse.getId(), 0L);
                summary.add(new AlertCountByWarehouse(warehouse.getId(), warehouse.getName(), count));
            }

            webhookNotificationService.sendDailySummaryNotification(summary);
            logger.info("Daily summary task completed, {} warehouses in total", summary.size());
        } catch (Exception e) {
            logger.error("Daily summary task failed: {}", e.getMessage(), e);
        }
    }
}
