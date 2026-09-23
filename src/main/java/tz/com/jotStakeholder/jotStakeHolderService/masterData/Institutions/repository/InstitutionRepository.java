package tz.com.jotStakeholder.jotStakeHolderService.masterData.Institutions.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Institutions.entities.Institution;

public interface InstitutionRepository extends JpaRepository<Institution,Long> {
}
