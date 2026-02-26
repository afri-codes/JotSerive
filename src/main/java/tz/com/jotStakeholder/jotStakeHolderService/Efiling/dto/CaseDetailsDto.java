package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaseDetailsDto {
    private String filing_date;
    private String case_reference;
    private String case_no;
    private String case_code;
    private String court;
    private String court_level;
    private String case_type;
    private String case_subtype;
}
