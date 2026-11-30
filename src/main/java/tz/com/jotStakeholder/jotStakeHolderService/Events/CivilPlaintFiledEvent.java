package tz.com.jotStakeholder.jotStakeHolderService.Events;


import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FiledDocumentsResponse;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CivilPlaintDto;

public record CivilPlaintFiledEvent(CivilPlaintDto civilPlaintDto, FiledDocumentsResponse filedDocuments) {}
