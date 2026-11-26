package tz.com.jotStakeholder.jotStakeHolderService.Events;


import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.AppealCaseDto;

public record CivilAppealFiledEvent(AppealCaseDto appealCaseDto) {}
