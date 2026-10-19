package tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.entity.InstitutionCode;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ApiEnvironment;

import java.util.Optional;

public interface InstituationCodeRepository extends JpaRepository<InstitutionCode,Long> {
    Optional<InstitutionCode> findByInstitutionNameAndEnvironment(
            String institutionName,
            ApiEnvironment environment
    );
}
