package tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InstituationCodeDto {
    private String institutionName;
    private String institutionAbbreviation;
    private String systemName;
    private String approvedBy;
    private String environment;
}
