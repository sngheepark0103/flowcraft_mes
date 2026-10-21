package com.flowcraft.mes.domain.item.repository;

import com.flowcraft.mes.domain.item.entity.Item;
import com.flowcraft.mes.domain.item.entity.ItemType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    Optional<Item> findByItemCode(String itemCode);
    List<Item> findByItemType(ItemType itemType);
}
