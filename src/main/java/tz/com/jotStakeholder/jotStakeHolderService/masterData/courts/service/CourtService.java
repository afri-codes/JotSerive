package tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.entities.Court;

import java.util.List;

public interface CourtService {
    Page<MasterDataResponseDto> getAllCourts(Pageable pageable);
    void addCourt();
}
