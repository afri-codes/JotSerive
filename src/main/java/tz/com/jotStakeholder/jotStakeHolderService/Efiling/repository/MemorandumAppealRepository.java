package tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.MemorandumAppeal;

import java.util.Optional;
import java.util.UUID;

public interface MemorandumAppealRepository extends JpaRepository<MemorandumAppeal, UUID> {
    Optional<MemorandumAppeal> findByNoticeReference(String noticeReference);
}
