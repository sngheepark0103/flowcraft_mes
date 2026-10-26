package com.flowcraft.mes.domain.inventory.repository;

import com.flowcraft.mes.domain.inventory.entity.Inventory;
import com.flowcraft.mes.domain.item.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByItemAndWarehouseCode(Item item, String warehouseCode);
}
