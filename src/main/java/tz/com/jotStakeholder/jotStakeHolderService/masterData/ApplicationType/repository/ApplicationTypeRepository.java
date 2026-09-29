package tz.com.jotStakeholder.jotStakeHolderService.masterData.ApplicationType.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ApplicationType.entities.ApplicationType;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.entities.CourtSubmission;

import java.util.Optional;
import java.util.UUID;

public interface ApplicationTypeRepository extends JpaRepository<ApplicationType,Long> {
    Optional<ApplicationType> findByUuid(UUID uuid);

}
