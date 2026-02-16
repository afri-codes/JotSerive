package tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.ReplyDocument;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReplyDocumentRepository extends JpaRepository<ReplyDocument, UUID> {


}
