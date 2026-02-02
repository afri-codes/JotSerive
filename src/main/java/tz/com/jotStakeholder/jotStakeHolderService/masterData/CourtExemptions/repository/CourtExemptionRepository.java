package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.entities.CourtExemption;

@Repository
public interface CourtExemptionRepository extends JpaRepository<CourtExemption, Long> {

}
