package com.inventory.alert.service;

import com.inventory.alert.entity.Inventory;
import com.inventory.alert.entity.StockTransaction;
import com.inventory.alert.repository.InventoryRepository;
import com.inventory.alert.repository.StockTransactionRepository;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class InventoryService {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private StockTransactionRepository stockTransactionRepository;

    @Autowired
    private InventoryAlertService inventoryAlertService;

    public List<Inventory> findAll() {
        return inventoryRepository.findAll();
    }

    public Optional<Inventory> findById(Long id) {
        return inventoryRepository.findById(id);
    }

    public Optional<Inventory> findByWarehouseIdAndSkuId(Long warehouseId, Long skuId) {
        return inventoryRepository.findByWarehouseIdAndSkuId(warehouseId, skuId);
    }

    public List<Inventory> findByWarehouseId(Long warehouseId) {
        return inventoryRepository.findByWarehouseId(warehouseId);
    }

    public List<Inventory> findBySkuId(Long skuId) {
        return inventoryRepository.findBySkuId(skuId);
    }

    @Transactional
    public Inventory stockIn(Long warehouseId, Long skuId, Integer quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("入库数量必须大于0");
        }

        Inventory inventory = inventoryRepository.findByWarehouseIdAndSkuIdWithLock(warehouseId, skuId)
                .orElseGet(() -> {
                    Inventory inv = new Inventory();
                    inv.setWarehouseId(warehouseId);
                    inv.setSkuId(skuId);
                    inv.setQuantity(0);
                    return inv;
                });

        inventory.setQuantity(inventory.getQuantity() + quantity);
        inventory = inventoryRepository.save(inventory);

        StockTransaction transaction = new StockTransaction();
        transaction.setWarehouseId(warehouseId);
        transaction.setSkuId(skuId);
        transaction.setTransactionType(StockTransaction.TransactionType.IN);
        transaction.setQuantity(quantity);
        stockTransactionRepository.save(transaction);

        inventoryAlertService.checkAlertState(warehouseId, skuId, inventory.getQuantity());

        return inventory;
    }

    @Transactional
    public Inventory stockOut(Long warehouseId, Long skuId, Integer quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("出库数量必须大于0");
        }

        Inventory inventory = inventoryRepository.findByWarehouseIdAndSkuIdWithLock(warehouseId, skuId)
                .orElseThrow(() -> new IllegalArgumentException("库存记录不存在"));

        if (inventory.getQuantity() < quantity) {
            throw new IllegalStateException("库存不足，当前库存: " + inventory.getQuantity() + ", 出库数量: " + quantity);
        }

        inventory.setQuantity(inventory.getQuantity() - quantity);
        inventory = inventoryRepository.save(inventory);

        StockTransaction transaction = new StockTransaction();
        transaction.setWarehouseId(warehouseId);
        transaction.setSkuId(skuId);
        transaction.setTransactionType(StockTransaction.TransactionType.OUT);
        transaction.setQuantity(quantity);
        stockTransactionRepository.save(transaction);

        inventoryAlertService.checkAlertState(warehouseId, skuId, inventory.getQuantity());

        return inventory;
    }

    @Transactional
    public void transfer(Long sourceWarehouseId, Long targetWarehouseId, Long skuId, Integer quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("调拨数量必须大于0");
        }
        if (sourceWarehouseId.equals(targetWarehouseId)) {
            throw new IllegalArgumentException("源仓和目标仓不能相同");
        }

        Inventory sourceInventory = inventoryRepository.findByWarehouseIdAndSkuIdWithLock(sourceWarehouseId, skuId)
                .orElseThrow(() -> new IllegalArgumentException("源仓库存记录不存在"));

        if (sourceInventory.getQuantity() < quantity) {
            throw new IllegalStateException("源仓库存不足，当前库存: " + sourceInventory.getQuantity() + ", 调拨数量: " + quantity);
        }

        sourceInventory.setQuantity(sourceInventory.getQuantity() - quantity);
        inventoryRepository.save(sourceInventory);

        StockTransaction outTransaction = new StockTransaction();
        outTransaction.setWarehouseId(sourceWarehouseId);
        outTransaction.setSkuId(skuId);
        outTransaction.setTransactionType(StockTransaction.TransactionType.TRANSFER_OUT);
        outTransaction.setQuantity(quantity);
        stockTransactionRepository.save(outTransaction);

        Inventory targetInventory = inventoryRepository.findByWarehouseIdAndSkuIdWithLock(targetWarehouseId, skuId)
                .orElseGet(() -> {
                    Inventory inv = new Inventory();
                    inv.setWarehouseId(targetWarehouseId);
                    inv.setSkuId(skuId);
                    inv.setQuantity(0);
                    return inv;
                });

        targetInventory.setQuantity(targetInventory.getQuantity() + quantity);
        inventoryRepository.save(targetInventory);

        StockTransaction inTransaction = new StockTransaction();
        inTransaction.setWarehouseId(targetWarehouseId);
        inTransaction.setSkuId(skuId);
        inTransaction.setTransactionType(StockTransaction.TransactionType.TRANSFER_IN);
        inTransaction.setQuantity(quantity);
        stockTransactionRepository.save(inTransaction);

        inventoryAlertService.checkAlertState(sourceWarehouseId, skuId, sourceInventory.getQuantity());
        inventoryAlertService.checkAlertState(targetWarehouseId, skuId, targetInventory.getQuantity());
    }
}
