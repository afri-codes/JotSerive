package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemorandumAppealDto {
   private Long noticeReference;
   private MemoAppealDetails memoAppealDetails;
   private CaseExemptionDto caseExemption;
   List<LegalPractitionerDto> legalPractitioner;
}
