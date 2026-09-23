package tz.com.jotStakeholder.jotStakeHolderService.masterData.ApplicationType.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ApplicationType.entities.ApplicationType;

public interface ApplicationTypeRepository extends JpaRepository<ApplicationType,Long> {
}
