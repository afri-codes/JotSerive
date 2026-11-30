package tz.com.jotStakeholder.jotStakeHolderService.Events;


import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FiledDocumentsResponse;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CivilApplicationDto;

public record CivilApplicationFiledEvent(CivilApplicationDto civilPlaintDto, FiledDocumentsResponse filedDocuments) {}
