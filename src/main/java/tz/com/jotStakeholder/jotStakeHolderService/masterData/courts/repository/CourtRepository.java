package tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.entities.Court;

import java.util.Optional;
import java.util.UUID;

public interface CourtRepository extends JpaRepository<Court, Long> {
    Optional<Court> findByUuid(UUID courtId);

    Optional<Court> findByCourtId(Long id);
}
