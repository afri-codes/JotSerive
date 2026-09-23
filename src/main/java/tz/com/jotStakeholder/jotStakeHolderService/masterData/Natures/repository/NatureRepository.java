package tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.entities.Nature;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface NatureRepository extends JpaRepository<Nature, Long> {

    Page<Nature> findAllByCaseRegisterId(long l, Pageable pageable);

    Optional<Nature> findByNatureId(Long id);

    Optional<Nature> findByUuid(UUID uuid);
}
