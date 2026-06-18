package com.inventory.alert.controller;

import com.inventory.alert.dto.AlertCountByWarehouse;
import com.inventory.alert.entity.InventoryAlert;
import com.inventory.alert.entity.Warehouse;
import com.inventory.alert.service.InventoryAlertService;
import com.inventory.alert.service.WarehouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/alerts")
public class InventoryAlertController {

    @Autowired
    private InventoryAlertService inventoryAlertService;

    @Autowired
    private WarehouseService warehouseService;

    @GetMapping
    public List<InventoryAlert> findAll() {
        return inventoryAlertService.findUnresolvedAlerts();
    }

    @GetMapping("/{id}")
    public ResponseEntity<InventoryAlert> findById(@PathVariable Long id) {
        return inventoryAlertService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/unresolved")
    public List<InventoryAlert> findUnresolvedAlerts() {
        return inventoryAlertService.findUnresolvedAlerts();
    }

    @GetMapping("/unresolved/warehouse/{warehouseId}")
    public List<InventoryAlert> findUnresolvedAlertsByWarehouse(@PathVariable Long warehouseId) {
        return inventoryAlertService.findUnresolvedAlertsByWarehouse(warehouseId);
    }

    @GetMapping("/unresolved/count")
    public long countUnresolvedAlerts() {
        return inventoryAlertService.countUnresolvedAlerts();
    }

    @GetMapping("/unresolved/count-by-warehouse")
    public List<AlertCountByWarehouse> countUnresolvedAlertsByWarehouse() {
        Map<Long, Long> countMap = inventoryAlertService.countUnresolvedAlertsGroupByWarehouse();
        List<AlertCountByWarehouse> result = new ArrayList<>();

        List<Warehouse> warehouses = warehouseService.findAll();
        for (Warehouse warehouse : warehouses) {
            Long count = countMap.getOrDefault(warehouse.getId(), 0L);
            result.add(new AlertCountByWarehouse(warehouse.getId(), warehouse.getName(), count));
        }

        return result;
    }

    @GetMapping("/resolved")
    public ResponseEntity<Page<InventoryAlert>> findResolvedAlerts(
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) String skuCode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<InventoryAlert> result = inventoryAlertService.findResolvedAlerts(warehouseId, skuCode, startTime, endTime, pageable);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}/resolve")
    public ResponseEntity<?> resolveAlert(@PathVariable Long id) {
        try {
            InventoryAlert alert = inventoryAlertService.resolveAlert(id);
            return ResponseEntity.ok(alert);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
