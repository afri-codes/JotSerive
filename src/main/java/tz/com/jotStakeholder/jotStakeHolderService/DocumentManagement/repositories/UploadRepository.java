package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.entities.Upload;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UploadRepository extends JpaRepository<Upload, UUID> {
    Optional<Upload> findByFileName(String fileName);

    // Upload ids are Long (BaseModel); the public identifier is the uuid column
    Optional<Upload> findByUuid(UUID uuid);
}
