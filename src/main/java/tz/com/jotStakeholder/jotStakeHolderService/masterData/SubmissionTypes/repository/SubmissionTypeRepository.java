package tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.entities.SubmissionTypes;

import java.util.Optional;

@Repository
public interface SubmissionTypeRepository extends JpaRepository<SubmissionTypes, Long> {

    Optional<SubmissionTypes> findBySubmissionTypeId(Long id);
}
