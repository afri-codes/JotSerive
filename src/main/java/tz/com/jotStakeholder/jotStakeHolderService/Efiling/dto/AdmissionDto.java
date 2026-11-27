package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.responses.AdmissionNatureResponseDto;

import java.util.List;
import java.util.UUID;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdmissionDto {

        private String referenceNumber;

        private String summary;

        private String prayers;

        private Boolean urgency;

        private String urgentReason;

        private String facts;

        private String factsVerification;

        private String currency;

        private Double value;

        private UUID caseSubtypeUuid;

        private UUID courtSubmissionUuid;

        private UUID courtUuid;

        private Boolean hasCourtFee;

        private String ninNumber;

        List<AdmissionNatureDto> nature;
}
