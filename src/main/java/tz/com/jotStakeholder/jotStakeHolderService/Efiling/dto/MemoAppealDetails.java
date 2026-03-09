package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemoAppealDetails {
    private String groundsAppeal;
    private String prayer;
    private String groundVerification;
    private String enablingLaw;
    private String facts;
    private String affidavitVerification;

}
