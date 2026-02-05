package tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AdmissionRepository extends JpaRepository<Admission, UUID> {


    @Query("SELECT MAX(a.id) FROM Admission a")
    Long findMaxId();

    Optional<Admission> findByReferenceNumber(String referenceNumber);

    Optional<Admission> findByUuid(UUID uuid);

    Optional<Admission> findByUuidAndLabel(UUID uuid, Labels draft);
}
