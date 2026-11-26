package tz.com.jotStakeholder.jotStakeHolderService.masterData.Institutions.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.entity.InstitutionCode;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Institutions.entities.Institution;

import java.util.Optional;

public interface InstitutionRepository extends JpaRepository<Institution,Long> {
}
