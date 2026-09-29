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
public class CoaCaseDetailsDto {
    private String filingDate;
    private String appealReference;
    private String NoticeNo;
    private String registeredCode;
    private String court;
    private String courtLevel;
    private String caseType;
    private String caseSubtype;
    private List<PartiesResponseDto> complainants;
    private List<PartiesResponseDto> respondents;
}
