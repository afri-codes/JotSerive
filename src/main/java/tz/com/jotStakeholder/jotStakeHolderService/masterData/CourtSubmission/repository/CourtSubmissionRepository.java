package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.entities.CourtSubmission;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CourtSubmissionRepository extends JpaRepository<CourtSubmission, Long> {

    Page<CourtSubmission> findAllByCaseRegisterId(long l, Pageable pageable);

    Optional<CourtSubmission> findByCourtSubmissionId(Long id);

    Optional<CourtSubmission> findByUuid(UUID uuid);
}
