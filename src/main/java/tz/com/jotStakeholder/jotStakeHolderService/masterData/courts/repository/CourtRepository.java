package tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.entities.Court;

public interface CourtRepository extends JpaRepository<Court, Long> {
}
