package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Civil;
import tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.annotations.LookExist;

import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppealCaseDto {

        @NotNull
        @LookExist(entity = Civil.class,
                message = "Case Reference not found")
        private String caseReference;

        @NotNull
        private String groundOfAppeal;

        @NotNull
        private String appealType;

        private CaseAdmissionDto admission;

        private List<CaseComplainantDto> complainant;

        private List<CaseRespondentDto> respondent;

        private CaseExemptionDto caseExemption;

        private List<CaseLegalPractitionerDto> legalPractitioner;

        CaseExistingComplainantsDto existingComplainants;

        CaseExistingRespondentsDto existingRespondents;

        @NotEmpty(message = "At least one file must be provided")
        private List<@Valid DocumentFileReference> files;

}
