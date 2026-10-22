package com.flowcraft.mes.domain.pop.controller;

import com.flowcraft.mes.domain.pop.entity.WorkExecution;
import com.flowcraft.mes.domain.pop.repository.WorkExecutionRepository;
import com.flowcraft.mes.global.common.ApiResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/pop")
@RequiredArgsConstructor
public class PopController {

    private final WorkExecutionRepository workExecutionRepository;

    @GetMapping("/executions")
    public ApiResponse<List<WorkExecution>> getAllExecutions() {
        return ApiResponse.success(workExecutionRepository.findAll());
    }

    @GetMapping("/executions/latest")
    public ApiResponse<WorkExecution> getLatestExecution() {
        List<WorkExecution> all = workExecutionRepository.findAll();
        if (all.isEmpty()) {
            return ApiResponse.success(null);
        }
        return ApiResponse.success(all.get(all.size() - 1));
    }

    @PostMapping("/start")
    @Transactional
    public ApiResponse<WorkExecution> startWork(@RequestBody StartWorkRequest request) {
        WorkExecution execution = WorkExecution.builder()
                .workOrderNo(request.getWorkOrderNo() != null ? request.getWorkOrderNo() : "WO-20261021-008")
                .workerId(request.getWorkerId() != null ? request.getWorkerId() : "EMP-9612")
                .workerName(request.getWorkerName() != null ? request.getWorkerName() : "박승희 연구원")
                .machineCode(request.getMachineCode() != null ? request.getMachineCode() : "CNC-LATHE-02")
                .build();
        execution.start();
        WorkExecution saved = workExecutionRepository.save(execution);
        return ApiResponse.success("작업이 성공적으로 시작되었습니다.", saved);
    }

    @PostMapping("/pause")
    @Transactional
    public ApiResponse<WorkExecution> pauseWork(@RequestBody(required = false) ActionRequest request) {
        List<WorkExecution> all = workExecutionRepository.findAll();
        if (all.isEmpty()) {
            return ApiResponse.error(404, "진행 중인 작업 실적이 없습니다.");
        }
        WorkExecution execution = all.get(all.size() - 1);
        execution.pause();
        return ApiResponse.success("작업이 일시정지되었습니다.", execution);
    }

    @PostMapping("/resume")
    @Transactional
    public ApiResponse<WorkExecution> resumeWork() {
        List<WorkExecution> all = workExecutionRepository.findAll();
        if (all.isEmpty()) {
            return ApiResponse.error(404, "진행 중인 작업 실적이 없습니다.");
        }
        WorkExecution execution = all.get(all.size() - 1);
        execution.resume();
        return ApiResponse.success("작업이 재개되었습니다.", execution);
    }

    @PostMapping("/complete")
    @Transactional
    public ApiResponse<WorkExecution> completeWork(@RequestBody CompleteWorkRequest request) {
        List<WorkExecution> all = workExecutionRepository.findAll();
        if (all.isEmpty()) {
            return ApiResponse.error(404, "진행 중인 작업 실적이 없습니다.");
        }
        WorkExecution execution = all.get(all.size() - 1);
        execution.complete(
                request.getGoodQty() != null ? request.getGoodQty() : BigDecimal.ZERO,
                request.getDefectQty() != null ? request.getDefectQty() : BigDecimal.ZERO,
                request.getDefectReason()
        );
        return ApiResponse.success("작업이 성공적으로 완료되었습니다.", execution);
    }

    @Getter
    @NoArgsConstructor
    public static class StartWorkRequest {
        private String workOrderNo;
        private String workerId;
        private String workerName;
        private String machineCode;
    }

    @Getter
    @NoArgsConstructor
    public static class ActionRequest {
        private String reason;
    }

    @Getter
    @NoArgsConstructor
    public static class CompleteWorkRequest {
        private BigDecimal goodQty;
        private BigDecimal defectQty;
        private String defectReason;
    }
}
