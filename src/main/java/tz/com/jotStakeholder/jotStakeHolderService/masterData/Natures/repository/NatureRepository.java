package tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.entities.Nature;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface NatureRepository extends JpaRepository<Nature, Long> {

    Optional<Nature> findByUuid(UUID natureId);

    Optional<Nature> findByNatureId(Long id);
}
