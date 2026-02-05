package tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Civil;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.CivilAssignment;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CivilAssignmentRepository extends JpaRepository<CivilAssignment, UUID> {


}
