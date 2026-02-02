package tz.com.jotStakeholder.jotStakeHolderService.Events;


import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.ApplicationDto;

public record CaseAdmissionCreatedEvent(String admissionId, ApplicationDto applicationDto
) {}
