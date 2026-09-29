package tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Complainant;

import java.util.List;
import java.util.UUID;

@Repository
public interface ComplainantRepository extends JpaRepository<Complainant, UUID> {

    List<Complainant> findByAppealNoticeId(Long appealNoticeId);
}
