package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class DecisionDto {
    private String caseReference;
    private String decisionType;
    private String referenceNumber;
    private LocalDate decisionDate;
    private String decision;
    private String proceedings;
}
