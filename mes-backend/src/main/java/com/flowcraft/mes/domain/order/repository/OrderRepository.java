package com.flowcraft.mes.domain.order.repository;

import com.flowcraft.mes.domain.order.entity.Order;
import com.flowcraft.mes.domain.order.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByOrderNo(String orderNo);
    List<Order> findByOrderStatus(OrderStatus orderStatus);

    // [학습 포인트] JPQL Fetch Join: N+1 문제 없이 한 번의 쿼리로 Item 정보까지 함께 가져옵니다.
    @Query("SELECT o FROM Order o JOIN FETCH o.item ORDER BY o.dueDate ASC")
    List<Order> findAllWithItem();
}
