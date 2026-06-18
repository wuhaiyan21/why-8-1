package com.inventory.alert.repository;

import com.inventory.alert.entity.InventoryAlert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryAlertRepository extends JpaRepository<InventoryAlert, Long> {
    Optional<InventoryAlert> findByWarehouseIdAndSkuIdAndResolvedFalse(Long warehouseId, Long skuId);

    List<InventoryAlert> findByWarehouseIdAndResolvedFalse(Long warehouseId);

    List<InventoryAlert> findByResolvedFalse();

    List<InventoryAlert> findByResolvedFalseOrderByCreatedAtDesc();

    @Query("SELECT a.warehouseId, COUNT(a) FROM InventoryAlert a WHERE a.resolved = false GROUP BY a.warehouseId")
    List<Object[]> countUnresolvedAlertsByWarehouse();

    long countByResolvedFalse();

    long countByWarehouseIdAndResolvedFalse(Long warehouseId);

    @Query("SELECT a FROM InventoryAlert a WHERE a.resolved = true " +
           "AND (:warehouseId IS NULL OR a.warehouseId = :warehouseId) " +
           "AND (:skuCode IS NULL OR a.skuCode LIKE CONCAT('%', :skuCode, '%')) " +
           "AND (:startTime IS NULL OR a.resolvedAt >= :startTime) " +
           "AND (:endTime IS NULL OR a.resolvedAt <= :endTime) " +
           "ORDER BY a.resolvedAt DESC")
    Page<InventoryAlert> findResolvedAlerts(
            @Param("warehouseId") Long warehouseId,
            @Param("skuCode") String skuCode,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);
}
