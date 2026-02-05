package tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.ReplySubmission;

import java.util.UUID;

@Repository
public interface ReplySubmissionRepository extends JpaRepository<ReplySubmission, UUID> {


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT COUNT(r) FROM ReplySubmission r WHERE r.caseNumber = :caseNumber")
    long countForUpdate(@Param("caseNumber") String caseNumber);
}
