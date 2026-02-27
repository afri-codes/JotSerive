package tz.com.jotStakeholder.jotStakeHolderService.GateWay.auth;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class GatewayAuthService {
    private final RestTemplate restTemplate;
    private final GatewayAuthProperties gatewayAuthProperties;

    public GatewayAuthResponse authenticate() {
        try {
            Map<String, String> requestBody = Map.of(
                    "access_username", gatewayAuthProperties.getUsername(),
                    "access_password", gatewayAuthProperties.getPassword()
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, String>> request =
                    new HttpEntity<>(requestBody, headers);

            ResponseEntity<GatewayAuthResponse> response =
                    restTemplate.postForEntity(
                            gatewayAuthProperties.getUrl(),
                            request,
                            GatewayAuthResponse.class
                    );

            if (!response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null
                    || response.getBody().getAccessToken() == null) {

                throw new RuntimeException("Gateway login failed: " + response);
            }

            log.info("Gateway login success. UID: {}", response.getBody().getUuid());

            return response.getBody();

        } catch (Exception e) {
            log.error("Gateway authentication failed", e);
            throw new RuntimeException("Gateway login failed: " + e.getMessage());
        }
    }

    public String getAccessToken() {
        return authenticate().getAccessToken();
    }
}
