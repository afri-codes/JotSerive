package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.*;
import tz.com.jotStakeholder.jotStakeHolderService.Events.CivilPlaintFiledEvent;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.repository.InstitutionCodeRepository;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;

import java.time.LocalDate;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class CivilEFilingServiceImpl implements CivilEFilingService {


    private final CivilAdmissionService civilAdmissionService;
    private final RemarkRepository remarkRepository;
    private final CivilCasePartiesService civilCasePartiesService;
    private final CivilLagalPractitionerService civilLagalPractitionerService;
    private final InstitutionCodeRepository institutionCodeRepository;
    private final ApplicationEventPublisher eventPublisher;


    @Override
    public Admission plaintCase(String apiKey, CivilPlaintDto civilPlaintDto) {
//        validateApiKey(apiKey);
        try {
            Admission admission = civilAdmissionService.admissionPlainServiceMethod(civilPlaintDto);
            civilCasePartiesService.addOrUpdateComplainants(civilPlaintDto.getComplainant(), admission, null);
            civilCasePartiesService.addOrUpdateRespondents(civilPlaintDto.getRespondent(), admission, null);
            civilLagalPractitionerService.addOrUpdateLegalRepresentatives(civilPlaintDto.getLegalPractitioner(), admission);

            Remark remark = new Remark();
            remark.setUuid(UUID.randomUUID());
            remark.setAdmission(admission);
            remark.setReason("For Filing Plaint Admission");
            remark.setDate(LocalDate.now());
            remark.setCreatedBy("SYSTEM");
            remarkRepository.save(remark);

            civilPlaintDto.getAdmission().setReferenceNo(admission.getReferenceNumber());

            // Sent to Kafka only after the transaction commits
            eventPublisher.publishEvent(new CivilPlaintFiledEvent(civilPlaintDto));

            return admission;

        } catch (JotException e) {
            throw e;
        } catch (Exception e) {
            log.error("[CivilEFilingServiceImpl.plaintCase] Error filing case", e);
            throw new JotException("Error filing case");
        }
    }

    private void validateApiKey(String apiKey) {
        if (apiKey == null || apiKey.isBlank() || institutionCodeRepository.findByApiKeyAndActiveTrue(apiKey).isEmpty()) {
            throw new JotException("Invalid or inactive API key", ResponseEnum.AUTH_ERROR);
        }
    }

}
