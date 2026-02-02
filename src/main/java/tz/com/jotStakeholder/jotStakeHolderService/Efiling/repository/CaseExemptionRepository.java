package tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.CaseExemption;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Complainant;

import java.util.UUID;

@Repository
public interface CaseExemptionRepository extends JpaRepository<CaseExemption, UUID> {

}
