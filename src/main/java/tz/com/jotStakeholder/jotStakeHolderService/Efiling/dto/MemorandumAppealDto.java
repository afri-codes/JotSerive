package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import lombok.*;
import org.apache.kafka.common.protocol.types.Field;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemorandumAppealDto {
   private String noticeReference;
   private MemoAppealDetails memoAppealDetails;
   private CaseExemptionDto caseExemption;
   private String nin;
}
