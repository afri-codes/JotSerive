package tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.AdmissionNature;

import java.util.List;
import java.util.UUID;

@Repository
public interface AdmissionNatureRepository extends JpaRepository<AdmissionNature, UUID> {

    List<AdmissionNature> findByAdmissionId(Long id);
}
