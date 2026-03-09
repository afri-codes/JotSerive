package tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.AppealAffidavit;

import java.util.UUID;

public interface AppealAffidavitRepository extends JpaRepository<AppealAffidavit, UUID> {

}
