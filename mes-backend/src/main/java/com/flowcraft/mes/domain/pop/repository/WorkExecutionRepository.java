package com.flowcraft.mes.domain.pop.repository;

import com.flowcraft.mes.domain.pop.entity.ExecutionStatus;
import com.flowcraft.mes.domain.pop.entity.WorkExecution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkExecutionRepository extends JpaRepository<WorkExecution, Long> {
    List<WorkExecution> findByStatus(ExecutionStatus status);
    List<WorkExecution> findByMachineCode(String machineCode);
}
