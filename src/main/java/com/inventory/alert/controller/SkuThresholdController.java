package com.inventory.alert.controller;

import com.inventory.alert.dto.SkuThresholdRequest;
import com.inventory.alert.entity.Inventory;
import com.inventory.alert.entity.SkuThreshold;
import com.inventory.alert.service.InventoryAlertService;
import com.inventory.alert.service.InventoryService;
import com.inventory.alert.service.SkuThresholdService;
import com.inventory.alert.service.SkuService;
import com.inventory.alert.service.WarehouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/thresholds")
public class SkuThresholdController {

    @Autowired
    private SkuThresholdService skuThresholdService;

    @Autowired
    private WarehouseService warehouseService;

    @Autowired
    private SkuService skuService;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private InventoryAlertService inventoryAlertService;

    @GetMapping
    public List<SkuThreshold> findAll() {
        return skuThresholdService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SkuThreshold> findById(@PathVariable Long id) {
        return skuThresholdService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/warehouse/{warehouseId}")
    public List<SkuThreshold> findByWarehouseId(@PathVariable Long warehouseId) {
        return skuThresholdService.findByWarehouseId(warehouseId);
    }

    @GetMapping("/sku/{skuId}")
    public List<SkuThreshold> findBySkuId(@PathVariable Long skuId) {
        return skuThresholdService.findBySkuId(skuId);
    }

    @GetMapping("/warehouse/{warehouseId}/sku/{skuId}")
    public ResponseEntity<SkuThreshold> findByWarehouseIdAndSkuId(@PathVariable Long warehouseId, @PathVariable Long skuId) {
        return skuThresholdService.findByWarehouseIdAndSkuId(warehouseId, skuId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody SkuThresholdRequest request) {
        if (request.getWarehouseId() == null || request.getSkuId() == null
                || request.getMinThreshold() == null || request.getLeadTimeDays() == null) {
            return ResponseEntity.badRequest().body("参数不完整");
        }

        if (request.getMinThreshold() < 0) {
            return ResponseEntity.badRequest().body("最低库存阈值不能为负数");
        }
        if (request.getLeadTimeDays() <= 0) {
            return ResponseEntity.badRequest().body("补货提前期必须大于0");
        }

        if (!warehouseService.existsById(request.getWarehouseId())) {
            return ResponseEntity.badRequest().body("仓库不存在");
        }
        if (!skuService.existsById(request.getSkuId())) {
            return ResponseEntity.badRequest().body("SKU不存在");
        }

        if (skuThresholdService.findByWarehouseIdAndSkuId(request.getWarehouseId(), request.getSkuId()).isPresent()) {
            return ResponseEntity.badRequest().body("该仓库该SKU的阈值配置已存在");
        }

        SkuThreshold threshold = new SkuThreshold();
        threshold.setWarehouseId(request.getWarehouseId());
        threshold.setSkuId(request.getSkuId());
        threshold.setMinThreshold(request.getMinThreshold());
        threshold.setLeadTimeDays(request.getLeadTimeDays());

        threshold = skuThresholdService.save(threshold);

        inventoryService.findByWarehouseIdAndSkuId(request.getWarehouseId(), request.getSkuId())
                .ifPresent(inv -> inventoryAlertService.checkAlertState(inv.getWarehouseId(), inv.getSkuId(), inv.getQuantity()));

        return ResponseEntity.ok(threshold);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody SkuThresholdRequest request) {
        return skuThresholdService.findById(id)
                .map(threshold -> {
                    if (request.getMinThreshold() != null) {
                        if (request.getMinThreshold() < 0) {
                            return ResponseEntity.badRequest().body("最低库存阈值不能为负数");
                        }
                        threshold.setMinThreshold(request.getMinThreshold());
                    }
                    if (request.getLeadTimeDays() != null) {
                        if (request.getLeadTimeDays() <= 0) {
                            return ResponseEntity.badRequest().body("补货提前期必须大于0");
                        }
                        threshold.setLeadTimeDays(request.getLeadTimeDays());
                    }

                    SkuThreshold saved = skuThresholdService.save(threshold);

                    inventoryService.findByWarehouseIdAndSkuId(saved.getWarehouseId(), saved.getSkuId())
                            .ifPresent(inv -> inventoryAlertService.checkAlertState(inv.getWarehouseId(), inv.getSkuId(), inv.getQuantity()));

                    return ResponseEntity.ok(saved);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (skuThresholdService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        skuThresholdService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
