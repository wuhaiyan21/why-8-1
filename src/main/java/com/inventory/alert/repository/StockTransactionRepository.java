package com.inventory.alert.repository;

import com.inventory.alert.entity.StockTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface StockTransactionRepository extends JpaRepository<StockTransaction, Long> {

    @Query("SELECT COALESCE(SUM(t.quantity), 0) FROM StockTransaction t " +
            "WHERE t.warehouseId = :warehouseId AND t.skuId = :skuId " +
            "AND t.transactionType = 'OUT' AND t.createdAt >= :startDate")
    Long sumOutQuantityInPeriod(@Param("warehouseId") Long warehouseId,
                                 @Param("skuId") Long skuId,
                                 @Param("startDate") LocalDateTime startDate);
}
