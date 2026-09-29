package tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Complainant;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Respondent;

import java.util.List;
import java.util.UUID;

@Repository
public interface RespondentRepository extends JpaRepository<Respondent, UUID> {

    List<Respondent> findByAppealNoticeId(Long id);
}
