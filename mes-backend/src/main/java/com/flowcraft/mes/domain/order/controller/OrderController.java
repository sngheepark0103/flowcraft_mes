package com.flowcraft.mes.domain.order.controller;

import com.flowcraft.mes.domain.order.entity.Order;
import com.flowcraft.mes.domain.order.repository.OrderRepository;
import com.flowcraft.mes.global.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderRepository orderRepository;

    @GetMapping
    public ApiResponse<List<Order>> getOrders() {
        // [학습 포인트] N+1 방지를 위해 Fetch Join 쿼리 메서드 호출
        List<Order> orders = orderRepository.findAllWithItem();
        return ApiResponse.success(orders);
    }
}
