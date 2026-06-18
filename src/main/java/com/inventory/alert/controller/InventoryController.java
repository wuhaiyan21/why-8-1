package com.inventory.alert.controller;

import com.inventory.alert.dto.StockOperationRequest;
import com.inventory.alert.dto.StockTransferRequest;
import com.inventory.alert.entity.Inventory;
import com.inventory.alert.service.InventoryService;
import com.inventory.alert.service.SkuService;
import com.inventory.alert.service.WarehouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventories")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private WarehouseService warehouseService;

    @Autowired
    private SkuService skuService;

    @GetMapping
    public List<Inventory> findAll() {
        return inventoryService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Inventory> findById(@PathVariable Long id) {
        return inventoryService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/warehouse/{warehouseId}")
    public List<Inventory> findByWarehouseId(@PathVariable Long warehouseId) {
        return inventoryService.findByWarehouseId(warehouseId);
    }

    @GetMapping("/sku/{skuId}")
    public List<Inventory> findBySkuId(@PathVariable Long skuId) {
        return inventoryService.findBySkuId(skuId);
    }

    @GetMapping("/warehouse/{warehouseId}/sku/{skuId}")
    public ResponseEntity<Inventory> findByWarehouseIdAndSkuId(@PathVariable Long warehouseId, @PathVariable Long skuId) {
        return inventoryService.findByWarehouseIdAndSkuId(warehouseId, skuId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/stock-in")
    public ResponseEntity<?> stockIn(@RequestBody StockOperationRequest request) {
        if (request.getWarehouseId() == null || request.getSkuId() == null || request.getQuantity() == null) {
            return ResponseEntity.badRequest().body("参数不完整");
        }

        if (!warehouseService.existsById(request.getWarehouseId())) {
            return ResponseEntity.badRequest().body("仓库不存在");
        }
        if (!skuService.existsById(request.getSkuId())) {
            return ResponseEntity.badRequest().body("SKU不存在");
        }

        try {
            Inventory inventory = inventoryService.stockIn(request.getWarehouseId(), request.getSkuId(), request.getQuantity());
            return ResponseEntity.ok(inventory);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/stock-out")
    public ResponseEntity<?> stockOut(@RequestBody StockOperationRequest request) {
        if (request.getWarehouseId() == null || request.getSkuId() == null || request.getQuantity() == null) {
            return ResponseEntity.badRequest().body("参数不完整");
        }

        if (!warehouseService.existsById(request.getWarehouseId())) {
            return ResponseEntity.badRequest().body("仓库不存在");
        }
        if (!skuService.existsById(request.getSkuId())) {
            return ResponseEntity.badRequest().body("SKU不存在");
        }

        try {
            Inventory inventory = inventoryService.stockOut(request.getWarehouseId(), request.getSkuId(), request.getQuantity());
            return ResponseEntity.ok(inventory);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestBody StockTransferRequest request) {
        if (request.getSourceWarehouseId() == null || request.getTargetWarehouseId() == null
                || request.getSkuId() == null || request.getQuantity() == null) {
            return ResponseEntity.badRequest().body("参数不完整");
        }

        if (!warehouseService.existsById(request.getSourceWarehouseId())) {
            return ResponseEntity.badRequest().body("源仓不存在");
        }
        if (!warehouseService.existsById(request.getTargetWarehouseId())) {
            return ResponseEntity.badRequest().body("目标仓不存在");
        }
        if (!skuService.existsById(request.getSkuId())) {
            return ResponseEntity.badRequest().body("SKU不存在");
        }

        try {
            inventoryService.transfer(request.getSourceWarehouseId(), request.getTargetWarehouseId(),
                    request.getSkuId(), request.getQuantity());
            return ResponseEntity.ok().body("调拨成功");
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
