package tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.entities.Court;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CourtRepository extends JpaRepository<Court, Long> {
    @Query("""
    SELECT c
    FROM Court c
    WHERE c.courtLevelId <> 6
    """)
    Page<Court> findAllExcludingCourtLevel6(Pageable pageable);
    Page<Court> findByCourtLevelIdIn(List<Long> courtLevelIds, Pageable pageable);

    Optional<Court> findByCourtId(Long id);

    Optional<Court> findByUuid(UUID uuid);
}
