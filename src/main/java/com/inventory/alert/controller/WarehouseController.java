package com.inventory.alert.controller;

import com.inventory.alert.dto.WarehouseRequest;
import com.inventory.alert.entity.Warehouse;
import com.inventory.alert.service.WarehouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/warehouses")
public class WarehouseController {

    @Autowired
    private WarehouseService warehouseService;

    @GetMapping
    public List<Warehouse> findAll() {
        return warehouseService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Warehouse> findById(@PathVariable Long id) {
        return warehouseService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody WarehouseRequest request) {
        if (request.getName() == null || request.getName().isEmpty()) {
            return ResponseEntity.badRequest().body("仓库名称不能为空");
        }

        if (warehouseService.findByName(request.getName()).isPresent()) {
            return ResponseEntity.badRequest().body("仓库名称已存在");
        }

        Warehouse warehouse = new Warehouse();
        warehouse.setName(request.getName());
        warehouse.setAddress(request.getAddress());

        return ResponseEntity.ok(warehouseService.save(warehouse));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody WarehouseRequest request) {
        return warehouseService.findById(id)
                .map(warehouse -> {
                    if (request.getName() != null && !request.getName().equals(warehouse.getName())) {
                        if (warehouseService.findByName(request.getName()).isPresent()) {
                            return ResponseEntity.badRequest().body("仓库名称已存在");
                        }
                        warehouse.setName(request.getName());
                    }
                    if (request.getAddress() != null) {
                        warehouse.setAddress(request.getAddress());
                    }
                    return ResponseEntity.ok(warehouseService.save(warehouse));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!warehouseService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        warehouseService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
