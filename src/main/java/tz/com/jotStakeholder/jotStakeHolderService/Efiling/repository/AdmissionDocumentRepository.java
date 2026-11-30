package tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Documents;

import java.util.UUID;

@Repository
public interface AdmissionDocumentRepository extends JpaRepository<Documents, UUID> {

    boolean existsByFile(String file);

}
