package com.inventory.alert.controller;

import com.inventory.alert.dto.AlertCountByWarehouse;
import com.inventory.alert.entity.InventoryAlert;
import com.inventory.alert.entity.Warehouse;
import com.inventory.alert.service.InventoryAlertService;
import com.inventory.alert.service.WarehouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
        return inventoryAlertService.findAll();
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
