package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.entities.CaseSubType;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.entities.CourtSubmission;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.entities.Court;
import tz.com.jotStakeholder.jotStakeHolderService.validation.LookupExists;

import java.util.List;
import java.util.UUID;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaseAdmissionDto {

        private String referenceNo;

        private String summary;

        private String prayers;

        @NotNull
        private Boolean urgency;

        private String urgentReason;

        private String facts;

        private String factsVerification;

        private String currency;

        private Double value;

        @NotNull
        @LookupExists(
                entity = CaseSubType.class,
                message = "Case subtype is required"
        )
        private UUID caseSubtypeUuid;

        @NotNull
        @LookupExists(
                entity = CourtSubmission.class,
                message = "Court submission is required"
        )
        private UUID courtSubmissionUuid;

        @NotNull
        @LookupExists(
                entity = Court.class,
                message = "Court is required"
        )
        private UUID courtUuid;

        @NotNull(message = "Court fee information is required")
        private Boolean hasCourtFee;

        @Valid
        private List<CaseAdmissionNatureDto> nature;

//        @NotNull
        private String apiKey;


}
