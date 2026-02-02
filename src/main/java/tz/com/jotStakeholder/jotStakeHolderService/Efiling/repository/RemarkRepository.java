package tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Remark;

import java.util.UUID;

@Repository
public interface RemarkRepository extends JpaRepository<Remark, UUID> {

}
