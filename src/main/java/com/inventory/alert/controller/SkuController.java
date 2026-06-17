package com.inventory.alert.controller;

import com.inventory.alert.dto.SkuRequest;
import com.inventory.alert.entity.Sku;
import com.inventory.alert.service.SkuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/skus")
public class SkuController {

    @Autowired
    private SkuService skuService;

    @GetMapping
    public List<Sku> findAll() {
        return skuService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Sku> findById(@PathVariable Long id) {
        return skuService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/code/{skuCode}")
    public ResponseEntity<Sku> findBySkuCode(@PathVariable String skuCode) {
        return skuService.findBySkuCode(skuCode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody SkuRequest request) {
        if (request.getSkuCode() == null || request.getSkuCode().isEmpty()) {
            return ResponseEntity.badRequest().body("SKU编码不能为空");
        }
        if (request.getName() == null || request.getName().isEmpty()) {
            return ResponseEntity.badRequest().body("SKU名称不能为空");
        }

        if (skuService.findBySkuCode(request.getSkuCode()).isPresent()) {
            return ResponseEntity.badRequest().body("SKU编码已存在");
        }

        Sku sku = new Sku();
        sku.setSkuCode(request.getSkuCode());
        sku.setName(request.getName());
        sku.setDescription(request.getDescription());

        return ResponseEntity.ok(skuService.save(sku));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody SkuRequest request) {
        return skuService.findById(id)
                .map(sku -> {
                    if (request.getSkuCode() != null && !request.getSkuCode().equals(sku.getSkuCode())) {
                        if (skuService.findBySkuCode(request.getSkuCode()).isPresent()) {
                            return ResponseEntity.badRequest().body("SKU编码已存在");
                        }
                        sku.setSkuCode(request.getSkuCode());
                    }
                    if (request.getName() != null) {
                        sku.setName(request.getName());
                    }
                    if (request.getDescription() != null) {
                        sku.setDescription(request.getDescription());
                    }
                    return ResponseEntity.ok(skuService.save(sku));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!skuService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        skuService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
