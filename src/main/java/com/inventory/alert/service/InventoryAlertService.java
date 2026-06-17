package com.inventory.alert.service;

import com.inventory.alert.entity.InventoryAlert;
import com.inventory.alert.entity.Sku;
import com.inventory.alert.entity.SkuThreshold;
import com.inventory.alert.entity.Warehouse;
import com.inventory.alert.repository.InventoryAlertRepository;
import com.inventory.alert.repository.StockTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class InventoryAlertService {

    @Autowired
    private InventoryAlertRepository inventoryAlertRepository;

    @Autowired
    private SkuThresholdService skuThresholdService;

    @Autowired
    private WarehouseService warehouseService;

    @Autowired
    private SkuService skuService;

    @Autowired
    private StockTransactionRepository stockTransactionRepository;

    @Autowired
    private WebhookNotificationService webhookNotificationService;

    @Value("${inventory.safety-stock-factor:1.5}")
    private double safetyStockFactor;

    public List<InventoryAlert> findAll() {
        return inventoryAlertRepository.findAll();
    }

    public Optional<InventoryAlert> findById(Long id) {
        return inventoryAlertRepository.findById(id);
    }

    public List<InventoryAlert> findUnresolvedAlerts() {
        return inventoryAlertRepository.findByResolvedFalseOrderByCreatedAtDesc();
    }

    public List<InventoryAlert> findUnresolvedAlertsByWarehouse(Long warehouseId) {
        return inventoryAlertRepository.findByWarehouseIdAndResolvedFalse(warehouseId);
    }

    public long countUnresolvedAlerts() {
        return inventoryAlertRepository.countByResolvedFalse();
    }

    public long countUnresolvedAlertsByWarehouse(Long warehouseId) {
        return inventoryAlertRepository.countByWarehouseIdAndResolvedFalse(warehouseId);
    }

    public Map<Long, Long> countUnresolvedAlertsGroupByWarehouse() {
        List<Object[]> results = inventoryAlertRepository.countUnresolvedAlertsByWarehouse();
        Map<Long, Long> countMap = new HashMap<>();
        for (Object[] result : results) {
            Long warehouseId = (Long) result[0];
            Long count = (Long) result[1];
            countMap.put(warehouseId, count);
        }
        return countMap;
    }

    @Transactional
    public void checkAndCreateAlert(Long warehouseId, Long skuId, Integer currentQuantity) {
        Optional<SkuThreshold> thresholdOpt = skuThresholdService.findByWarehouseIdAndSkuId(warehouseId, skuId);
        if (thresholdOpt.isEmpty()) {
            return;
        }

        SkuThreshold threshold = thresholdOpt.get();

        if (currentQuantity >= threshold.getMinThreshold()) {
            return;
        }

        Optional<InventoryAlert> existingAlert = inventoryAlertRepository.findByWarehouseIdAndSkuIdAndResolvedFalse(warehouseId, skuId);
        if (existingAlert.isPresent()) {
            return;
        }

        Warehouse warehouse = warehouseService.findById(warehouseId)
                .orElseThrow(() -> new IllegalArgumentException("仓库不存在"));
        Sku sku = skuService.findById(skuId)
                .orElseThrow(() -> new IllegalArgumentException("SKU不存在"));

        BigDecimal suggestedReplenishment = calculateSuggestedReplenishment(warehouseId, skuId, threshold);

        InventoryAlert alert = new InventoryAlert();
        alert.setWarehouseId(warehouseId);
        alert.setSkuId(skuId);
        alert.setWarehouseName(warehouse.getName());
        alert.setSkuCode(sku.getSkuCode());
        alert.setCurrentQuantity(currentQuantity);
        alert.setThreshold(threshold.getMinThreshold());
        alert.setSuggestedReplenishment(suggestedReplenishment);
        alert.setResolved(false);

        alert = inventoryAlertRepository.save(alert);

        webhookNotificationService.sendAlertNotification(alert);
    }

    @Transactional
    public void checkAndResolveAlert(Long warehouseId, Long skuId, Integer currentQuantity) {
        Optional<SkuThreshold> thresholdOpt = skuThresholdService.findByWarehouseIdAndSkuId(warehouseId, skuId);
        if (thresholdOpt.isEmpty()) {
            return;
        }

        SkuThreshold threshold = thresholdOpt.get();

        if (currentQuantity < threshold.getMinThreshold()) {
            return;
        }

        Optional<InventoryAlert> alertOpt = inventoryAlertRepository.findByWarehouseIdAndSkuIdAndResolvedFalse(warehouseId, skuId);
        if (alertOpt.isPresent()) {
            InventoryAlert alert = alertOpt.get();
            alert.setResolved(true);
            alert.setResolvedAt(LocalDateTime.now());
            inventoryAlertRepository.save(alert);
        }
    }

    private BigDecimal calculateSuggestedReplenishment(Long warehouseId, Long skuId, SkuThreshold threshold) {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        Long totalOutQuantity = stockTransactionRepository.sumOutQuantityInPeriod(warehouseId, skuId, thirtyDaysAgo);

        if (totalOutQuantity == null || totalOutQuantity == 0) {
            return BigDecimal.valueOf(threshold.getMinThreshold()).multiply(BigDecimal.valueOf(safetyStockFactor));
        }

        BigDecimal dailyAverage = BigDecimal.valueOf(totalOutQuantity).divide(BigDecimal.valueOf(30), 2, RoundingMode.HALF_UP);
        BigDecimal leadTimeDemand = dailyAverage.multiply(BigDecimal.valueOf(threshold.getLeadTimeDays()));
        BigDecimal safetyStock = leadTimeDemand.multiply(BigDecimal.valueOf(safetyStockFactor));

        return leadTimeDemand.add(safetyStock).setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional
    public InventoryAlert resolveAlert(Long alertId) {
        InventoryAlert alert = inventoryAlertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("预警记录不存在"));

        if (!alert.getResolved()) {
            alert.setResolved(true);
            alert.setResolvedAt(LocalDateTime.now());
            alert = inventoryAlertRepository.save(alert);
        }

        return alert;
    }
}
