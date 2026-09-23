package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.entities.CourtLevels;

import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourtLevelRepository extends JpaRepository<CourtLevels, Long> {

    @Query("""
    SELECT a FROM CourtLevels a
""")
    Page<CourtLevels> findAllCourtLevel(Pageable pageable);
    Page<CourtLevels> findByIdIn(List<Long> courtLevelIds, Pageable pageable);

    Optional<CourtLevels> findByCourtLevelId(Long id);
}
