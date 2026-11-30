package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.entities.UploadDocument;

import java.util.Optional;

@Repository
public interface UploadDocumentRepository extends JpaRepository<UploadDocument, Long> {

    // Checks every row, including ones marked deleted (deleted_at set), like Laravel's withTrashed()
    boolean existsByReferenceNumber(String referenceNumber);

    Optional<UploadDocument> findByReferenceNumber(String referenceNumber);
}
