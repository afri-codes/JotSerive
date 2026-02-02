package tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Complainant;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.LegalPractitioner;

import java.util.UUID;

@Repository
public interface LegalPractitionerRepository extends JpaRepository<LegalPractitioner, UUID> {

}
