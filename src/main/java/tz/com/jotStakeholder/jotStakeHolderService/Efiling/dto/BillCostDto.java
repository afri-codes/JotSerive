package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class BillCostDto {

    @NotBlank(message = "Bill Cost Particular must be provided")
    private String particular;

    @NotBlank(message = "Bill Amount must be provided")
    private Double amount;

    private String attachment;
}

