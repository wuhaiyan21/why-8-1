package com.inventory.alert.repository;

import com.inventory.alert.entity.SkuThreshold;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SkuThresholdRepository extends JpaRepository<SkuThreshold, Long> {
    Optional<SkuThreshold> findByWarehouseIdAndSkuId(Long warehouseId, Long skuId);

    List<SkuThreshold> findByWarehouseId(Long warehouseId);

    List<SkuThreshold> findBySkuId(Long skuId);
}
