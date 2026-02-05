package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppealTribunalDto {

  @NotNull
  private String quasiName;

  @NotNull
  private String caseNumber;

  @NotNull
  private String caseYear;

  private String appealCaseReference;

  private AdmissionDto admission;
  List<ComplainantDto> complainant;
  List<RespondentDto> respondent;
  private CaseExemptionDto caseExemption;
  List<LegalPractitionerDto> legalPractitioner;

}
