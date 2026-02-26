package tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Adjournment;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.EcmsCases;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface EcmsCaseRepository extends JpaRepository<EcmsCases, UUID> {

    Optional<EcmsCases> findByCaseReference(String caseReference);
}
