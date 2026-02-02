package tz.com.jotStakeholder.jotStakeHolderService.Events;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
@Slf4j
public class CaseECMSClient {

    @Value("${case.admission.url}")
    private String caseAdmissionUrl;

    private final RestTemplate restTemplate;

    public void sendAdmission(CaseECMSAdmissionDto dto) {
        restTemplate.postForEntity(
                caseAdmissionUrl,
                dto,
                Void.class
        );
    }
}
