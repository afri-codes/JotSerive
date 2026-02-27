package tz.com.jotStakeholder.jotStakeHolderService.GateWay.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tz.com.jotStakeholder.jotStakeHolderService.GateWay.auth.GatewayAuthService;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class GatewayService {
    private final RestTemplate restTemplate;
    private final GatewayAuthService gatewayAuthService;
    public <T> boolean post(
            String url,
            String payload,
            Class<T> responseType
    ) {
        try {
            String token = gatewayAuthService.getAccessToken();
            if (token == null || token.isBlank()) {
                log.error("Gateway token is missing. Aborting request.");
                return false;
            }
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));
            headers.set("x-access-token",token);

            HttpEntity<String> request =
                    new HttpEntity<>(payload, headers);

            ResponseEntity<T> response =
                    restTemplate.postForEntity(url, request, responseType);

            return response.getStatusCode().is2xxSuccessful();

        } catch (Exception e) {
            log.error("Gateway POST failed for url {}: {}", url, e.getMessage());
            return false;
        }
    }
}
