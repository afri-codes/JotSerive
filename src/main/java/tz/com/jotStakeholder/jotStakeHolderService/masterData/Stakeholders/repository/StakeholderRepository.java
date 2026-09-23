package tz.com.jotStakeholder.jotStakeHolderService.masterData.Stakeholders.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Stakeholders.entities.Stakeholder;

public interface StakeholderRepository  extends JpaRepository<Stakeholder, Long> {
}
