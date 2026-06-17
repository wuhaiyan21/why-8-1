package com.inventory.alert.service;

import com.inventory.alert.entity.Sku;
import com.inventory.alert.repository.SkuRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SkuService {

    @Autowired
    private SkuRepository skuRepository;

    public List<Sku> findAll() {
        return skuRepository.findAll();
    }

    public Optional<Sku> findById(Long id) {
        return skuRepository.findById(id);
    }

    public Optional<Sku> findBySkuCode(String skuCode) {
        return skuRepository.findBySkuCode(skuCode);
    }

    public Sku save(Sku sku) {
        return skuRepository.save(sku);
    }

    public void deleteById(Long id) {
        skuRepository.deleteById(id);
    }

    public boolean existsById(Long id) {
        return skuRepository.existsById(id);
    }
}
