package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.entities.CourtExemption;

import java.util.Optional;

@Repository
public interface CourtExemptionRepository extends JpaRepository<CourtExemption, Long> {

    Optional<CourtExemption> findByCourtExemptionId(Long id);
}
