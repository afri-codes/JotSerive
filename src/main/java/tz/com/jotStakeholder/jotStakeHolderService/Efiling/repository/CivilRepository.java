package tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.AppealDetail;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Civil;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CivilRepository extends JpaRepository<Civil, UUID> {

    Optional<Civil> findByReference(String appealCaseReference);

    Optional<Civil> findByReferenceAndLabel(String appealCaseReference, Labels labels);

    Optional<Civil> findByAdmissionId(Long id);
}
