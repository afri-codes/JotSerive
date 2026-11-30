package tz.com.jotStakeholder.jotStakeHolderService.Events;


import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FiledDocumentsResponse;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CaseBillOfCostDto;

public record CivilBillOfCostFiledEvent(CaseBillOfCostDto billOfCostDto, FiledDocumentsResponse filedDocuments) {

}
