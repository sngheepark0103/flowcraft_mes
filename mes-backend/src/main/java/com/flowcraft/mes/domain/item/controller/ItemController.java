package com.flowcraft.mes.domain.item.controller;

import com.flowcraft.mes.domain.item.entity.Item;
import com.flowcraft.mes.domain.item.repository.ItemRepository;
import com.flowcraft.mes.global.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * [학습 포인트 - REST Controller]
 * 기존 sky_mes의 Express 라우터/컨트롤러를 Spring Web의 @RestController로 전환한 예시입니다.
 */
@RestController
@RequestMapping("/api/v1/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemRepository itemRepository;

    @GetMapping
    public ApiResponse<List<Item>> getItems() {
        // db에서 품목 목록을 조회
        List<Item> items = itemRepository.findAll();
        return ApiResponse.success(items);
    }
}
