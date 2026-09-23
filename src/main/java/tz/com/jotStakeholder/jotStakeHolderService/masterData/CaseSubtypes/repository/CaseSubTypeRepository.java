package tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.entities.CaseSubType;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CaseSubTypeRepository extends JpaRepository<CaseSubType, Long> {


    @Query("""
    SELECT a FROM CaseSubType a
""")
    Page<CaseSubType> findAllCaseSubType(Pageable pageable);

    Page<CaseSubType> findAllByCaseRegisterId(long l, Pageable pageable);

    Optional<CaseSubType> findByCaseSubtypeId(Long id);

    Optional<CaseSubType> findByUuid(UUID uuid);
}
