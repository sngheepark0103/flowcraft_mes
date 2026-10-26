// config 은 웹 설정, 초기 데이터 생성을 위해 있는 폴더이다.
package com.flowcraft.mes.global.config;

import com.flowcraft.mes.domain.inventory.entity.Inventory;
import com.flowcraft.mes.domain.inventory.repository.InventoryRepository;
import com.flowcraft.mes.domain.item.entity.Item;
import com.flowcraft.mes.domain.item.entity.ItemType;
import com.flowcraft.mes.domain.item.repository.ItemRepository;
import com.flowcraft.mes.domain.order.entity.Order;
import com.flowcraft.mes.domain.order.repository.OrderRepository;
import com.flowcraft.mes.domain.pop.entity.WorkExecution;
import com.flowcraft.mes.domain.pop.repository.WorkExecutionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * [학습 포인트 - 초기 샘플 데이터 로더]
 * 애플리케이션 시작 시(CommandLineRunner) 테스트와 학습에 필요한 
 * 품목, 수주, 재고 샘플 데이터를 메모리 DB에 자동으로 채워 넣습니다.
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ItemRepository itemRepository;
    private final OrderRepository orderRepository;
    private final InventoryRepository inventoryRepository;
    private final WorkExecutionRepository workExecutionRepository;

    @Override
    public void run(String... args) {
        log.info(">>> FlowCraft MES 초기 마스터 데이터 로딩 시작...");

        // 1. 품목 등록
        Item shaft = Item.builder()
                .itemCode("SPINDLE-SHAFT-200")
                .itemName("정밀 고속 스핀들 샤프트")
                .itemType(ItemType.PRODUCT)
                .spec("Ø35 x 240L (SCM440)")
                .unit("EA")
                .safetyStock(new BigDecimal("50.00"))
                .unitCost(new BigDecimal("45000.00"))
                .build();
        itemRepository.save(shaft);

        Item flange = Item.builder()
                .itemCode("FLANGE-RING-100")
                .itemName("고압 배관 체결용 플랜지")
                .itemType(ItemType.PRODUCT)
                .spec("PCD 140 / 4-Hole")
                .unit("EA")
                .safetyStock(new BigDecimal("30.00"))
                .unitCost(new BigDecimal("28000.00"))
                .build();
        itemRepository.save(flange);

        // 2. 수주 등록
        Order order1 = Order.builder()
                .orderNo("ORD-20261021-001")
                .item(shaft)
                .customerName("현대정밀기계")
                .orderQty(new BigDecimal("500.00"))
                .dueDate(LocalDate.now().plusDays(7))
                .urgencyLevel(2)
                .build();
        orderRepository.save(order1);

        // 3. 재고 초기화
        Inventory inv = Inventory.builder()
                .item(shaft)
                .warehouseCode("WH-MAIN")
                .currentQty(new BigDecimal("120.00"))
                .safetyStock(new BigDecimal("50.00"))
                .build();
        inventoryRepository.save(inv);

        // 4. POP 실적 샘플
        WorkExecution exec = WorkExecution.builder()
                .workOrderNo("WO-20261021-008")
                .workerId("EMP-9612")
                .workerName("박승희 연구원")
                .machineCode("CNC-LATHE-02")
                .build();
        exec.start();
        workExecutionRepository.save(exec);

        log.info(">>> FlowCraft MES 초기 마스터 데이터 로딩 완료!");
    }
}
