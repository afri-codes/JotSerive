package tz.com.jotStakeholder.jotStakeHolderService.masterData.ExecutionMode.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ExecutionMode.entities.ExecutionMode;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExecutionModeRepository extends JpaRepository<ExecutionMode, Long> {

    Page<ExecutionMode> findAllByCaseRegisterId(long l, Pageable pageable);

    Optional<ExecutionMode> findByExecutionModeId(Long id);

    Optional<ExecutionMode> findByUuid(UUID uuid);
}
