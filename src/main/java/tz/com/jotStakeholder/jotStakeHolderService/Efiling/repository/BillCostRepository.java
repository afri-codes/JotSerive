package tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.BillCost;

import java.util.UUID;

@Repository
public interface BillCostRepository extends JpaRepository<BillCost, UUID> {

}
