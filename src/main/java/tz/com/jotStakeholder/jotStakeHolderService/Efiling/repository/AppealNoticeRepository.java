package tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.AppealNotice;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.MemorandumAppeal;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AppealNoticeRepository extends JpaRepository<AppealNotice, UUID> {

    Optional<AppealNotice> findByNoticeReference(String noticeReference);
    Optional<AppealNotice> findByAppealReference(String appealReference);
    Optional<AppealNotice> findByUuid(UUID uuid);
}
