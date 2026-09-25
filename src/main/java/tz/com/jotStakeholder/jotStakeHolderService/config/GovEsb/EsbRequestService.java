package tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.dto.VerifiedEsbRequestDto;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;

@Service
@RequiredArgsConstructor
@Slf4j
public class EsbRequestService {
    private final GovEsbHelper5 govEsbHelper;

    public VerifiedEsbRequestDto verify(String esbBody) throws Exception {
        log.info("Request body: {}", esbBody);
        String verifyingBody =
                govEsbHelper.verifyThenReturnData(
                        esbBody,
                        "json"
                );

        if (verifyingBody == null || verifyingBody.isBlank()) {
            throw new JotException(
                    "Signature verification has failed!!"
            );
        }

        log.info(
                "The verified body is JSON: {}",
                verifyingBody
        );

        log.info("The verified body is JSON to json {}", verifyingBody);
        JsonMapper jsonMapper = new JsonMapper();
        JsonNode esbDataNode = jsonMapper.readTree(verifyingBody);
        String requestId = esbDataNode.get("requestId").asText();
        JsonNode esbBodyNode = esbDataNode.get("esbBody");

        if (esbBodyNode.isMissingNode() || esbBodyNode.isNull()) {
            throw new JotException(
                    "esbBody is missing from verified payload"
            );
        }

        return new VerifiedEsbRequestDto(
                requestId,
                esbBodyNode
        );
    }
}
