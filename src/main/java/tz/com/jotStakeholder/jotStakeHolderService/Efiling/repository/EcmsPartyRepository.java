package tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.EcmsCaseParty;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface EcmsPartyRepository extends JpaRepository<EcmsCaseParty, UUID> {
   Optional<EcmsCaseParty> findByUuid(UUID uuid);
}
