package com.inventory.alert.service;

import com.inventory.alert.entity.SkuThreshold;
import com.inventory.alert.repository.SkuThresholdRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SkuThresholdService {

    @Autowired
    private SkuThresholdRepository skuThresholdRepository;

    public List<SkuThreshold> findAll() {
        return skuThresholdRepository.findAll();
    }

    public Optional<SkuThreshold> findById(Long id) {
        return skuThresholdRepository.findById(id);
    }

    public Optional<SkuThreshold> findByWarehouseIdAndSkuId(Long warehouseId, Long skuId) {
        return skuThresholdRepository.findByWarehouseIdAndSkuId(warehouseId, skuId);
    }

    public List<SkuThreshold> findByWarehouseId(Long warehouseId) {
        return skuThresholdRepository.findByWarehouseId(warehouseId);
    }

    public List<SkuThreshold> findBySkuId(Long skuId) {
        return skuThresholdRepository.findBySkuId(skuId);
    }

    public SkuThreshold save(SkuThreshold threshold) {
        return skuThresholdRepository.save(threshold);
    }

    public void deleteById(Long id) {
        skuThresholdRepository.deleteById(id);
    }
}
