package tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.dto;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VerifiedEsbRequestDto {
    private String requestId;
    private JsonNode esbBody;
}
