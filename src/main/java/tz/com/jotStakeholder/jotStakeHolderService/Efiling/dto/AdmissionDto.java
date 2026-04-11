package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.kafka.common.protocol.types.Field;

import java.time.LocalDate;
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

        private UUID caseSubtypeId;

        private UUID courtSubmissionId;

        private UUID courtId;

        private Boolean hasCourtFee;

        List<AdmissionNatureDto> nature;


}
