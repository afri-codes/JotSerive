package tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Decision;

public interface DecisionRepository extends JpaRepository<Decision,Long> {
}
