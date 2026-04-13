package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.entities.CourtSubmission;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CourtSubmissionRepository extends JpaRepository<CourtSubmission, Long> {

    Optional<CourtSubmission> findByUuid(UUID courtSubmissionId);

    Optional<CourtSubmission> findByCourtSubmissionId(Long id);
}
