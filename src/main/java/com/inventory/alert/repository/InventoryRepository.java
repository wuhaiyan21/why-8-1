package com.inventory.alert.repository;

import com.inventory.alert.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByWarehouseIdAndSkuId(Long warehouseId, Long skuId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Inventory i WHERE i.warehouseId = :warehouseId AND i.skuId = :skuId")
    Optional<Inventory> findByWarehouseIdAndSkuIdWithLock(@Param("warehouseId") Long warehouseId, @Param("skuId") Long skuId);

    List<Inventory> findByWarehouseId(Long warehouseId);

    List<Inventory> findBySkuId(Long skuId);
}
