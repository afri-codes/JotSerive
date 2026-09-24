package tz.com.jotStakeholder.jotStakeHolderService.masterData.Stakeholders.services;

import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Stakeholders.dto.StakeholderDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Stakeholders.entities.Stakeholder;

import java.util.List;
import java.util.Optional;

public interface StakeholderService {
    Stakeholder add(StakeholderDto stakeholderDto);
    List<MasterDataResponseDto> getAll();
    Optional<Stakeholder> getStakeholderById(Long stakeholderId);
    Stakeholder deleteById(Long stakeholderId);
    Stakeholder updateStakeholder(Long stakeholderId, StakeholderDto stakeholderDto);
    void fetchAndSaveStakeholder();
    String getStakeholderList(String esbBody) throws Exception;
}
