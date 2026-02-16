package tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.AdmissionNature;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.AppealDetail;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.ApplicationDetail;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AppealDetailsRepository extends JpaRepository<AppealDetail, UUID> {

}
