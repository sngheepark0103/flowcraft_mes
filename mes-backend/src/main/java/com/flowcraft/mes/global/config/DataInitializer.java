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
import com.flowcraft.mes.domain.user.entity.Role;
import com.flowcraft.mes.domain.user.entity.User;
import com.flowcraft.mes.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 로컬 개발 및 테스트 환경({@code dev} 프로파일) 전용 초기 마스터 데이터 시드(Seed) 로더.
 *
 * <p>애플리케이션 구동 시({@link CommandLineRunner}) H2 인메모리 데이터베이스에
 * 품목 마스터, 수주, 재고 원장 및 POP 작업 실적 샘플 데이터를 자동으로 적재한다.</p>
 *
 * <p>운영 환경({@code prod})에서는 {@link Profile @Profile("dev")} 제약에 의해
 * 기동이 원천 배제되어 프로덕션 데이터베이스의 오염을 방지한다.</p>
 */
@Slf4j
@Profile("dev")
@Configuration
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ItemRepository itemRepository;
    private final OrderRepository orderRepository;
    private final InventoryRepository inventoryRepository;
    private final WorkExecutionRepository workExecutionRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        log.info(">>> FlowCraft MES 초기 마스터 데이터 로딩 시작...");

        // 1. 품목 마스터 등록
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

        // 5. 시스템 사용자(작업자/관리자) 초기 계정 등록 (비밀번호: 1234)
        if (!userRepository.existsByWorkerId("EMP-9612")) {
            User adminUser = User.builder()
                    .workerId("EMP-9612")
                    .password(passwordEncoder.encode("1234")) // BCrypt 단방향 암호화
                    .name("박승희 관리자")
                    .department("스마트제조혁신팀")
                    .plantCode("PLANT-ULSAN")
                    .role(Role.ROLE_ADMIN)
                    .build();
            userRepository.save(adminUser);
        }
        if (!userRepository.existsByWorkerId("EMP-1001")) {
            User workerUser = User.builder()
                    .workerId("EMP-1001")
                    .password(passwordEncoder.encode("1234"))
                    .name("김철수 작업자")
                    .department("가공1팀")
                    .plantCode("PLANT-CHANGWON") // 타 공장 (BOLA 테스트용)
                    .role(Role.ROLE_WORKER)
                    .build();
            userRepository.save(workerUser);
        }
    }
}
