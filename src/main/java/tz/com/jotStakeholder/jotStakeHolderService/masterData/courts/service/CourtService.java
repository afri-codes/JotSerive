package tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.service;

import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;

import java.util.List;

public interface CourtService {
    void addCourt();
    List<MasterDataResponseDto> getAll();

    String getCourtList(String esbBody) throws Exception;
}
