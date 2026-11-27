package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaseDetailsDto {
    private String filingDate;
    private String caseReference;
    private String caseNo;
    private String caseCode;
    private String court;
    private String courtLevel;
    private String caseType;
    private String caseSubtype;
    private List<PartiesResponseDto> complainants;
    private List<PartiesResponseDto> respondents;
    private String status;

}
