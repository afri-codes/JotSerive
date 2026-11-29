package tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.CivilAssignmentDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Civil;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.CivilAssignment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CivilAssignmentRepository extends JpaRepository<CivilAssignment, UUID> {


    List<CivilAssignmentDto> findByCaseReference(String caseReference);

}
