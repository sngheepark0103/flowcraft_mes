package com.flowcraft.mes.domain.inventory.repository;

import com.flowcraft.mes.domain.inventory.entity.InventoryHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 재고 수불 이력(Audit Trail) 전용 JPA 저장소.
 * <p>대량 트랜잭션 데이터 조회를 위해 페이징(Pageable)을 기본 탑재한다.</p>
 */
@Repository
public interface InventoryHistoryRepository extends JpaRepository<InventoryHistory, Long> {

    // N+1 문제 없이 품목(Item)까지 한 번에 페이징 조회 (Fetch Join)
    @Query(value = "SELECT h FROM InventoryHistory h " +
            "JOIN FETCH h.inventory inv " +
            "JOIN FETCH inv.item i " +
            "WHERE inv.id = :inventoryId " +
            "ORDER BY h.id DESC",
             countQuery = "SELECT COUNT(h) FROM InventoryHistory h WHERE h.inventory,id = :inventoryId")

    // 특정 재고 원장의 수불 이력 페이징 조회 (최신순)
    Page<InventoryHistory> findByInventoryIdWithDetails(@Param("inventoryId") Long inventoryId, Pageable pageable);

    // 작업지시번호 또는 출하번호 기준 역추적 전체 조회
    List<InventoryHistory> findByReferenceNo(String referenceNo);
}
