package tz.com.jotStakeholder.jotStakeHolderService.Efiling.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.AdmissionDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.ApplicationDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Remark;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.RemarkRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Events.AdmissionEventPublisher;
import tz.com.jotStakeholder.jotStakeHolderService.Events.CaseAdmissionEventPublisher;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.CaseFiledProducer;

import java.time.LocalDate;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor

public class CaseEFilingServiceImpl implements CaseEFilingService {


    private final AdmissionService admissionService;
    private final RemarkRepository remarkRepository;
    private final CasePartiesService casePartiesService;
    private final LagalPractitionerService lagalPractitionerService;
    private final CaseAdmissionEventPublisher eventPublisher;
    private AdmissionEventPublisher publisher;
    private final CaseFiledProducer caseFiledProducer;


    @Override
    @Transactional
    public Admission applicationCase(ApplicationDto applicationDto) {

        try {
            Admission admission;

            if(applicationDto.getAdmission() == null) {
                log.info("Starting application case processing for Admission");
                return null;
            }else {

                if(applicationDto.getAdmission() == null) {
                    throw new JotException("Admission details must be provided.");
                }

                if(applicationDto.getComplainant().isEmpty() && applicationDto.getRespondent().isEmpty()) {
                    throw new JotException("At least one complainant or respondent must be provided.");
                }

                if(applicationDto.getLegalPractitioner().isEmpty()) {
                    throw new JotException("At least one legal practitioner must be provided.");
                }


                admission = admissionService.admissionServiceMethod(applicationDto);
                casePartiesService.addOrUpdateComplainants(applicationDto.getComplainant(), admission);
                casePartiesService.addOrUpdateRespondents(applicationDto.getRespondent(), admission);
                lagalPractitionerService.addOrUpdateLegalRepresentatives(applicationDto.getLegalPractitioner(), admission);

                Remark remark = new Remark();
                remark.setUuid(UUID.randomUUID());
                remark.setAdmission(admission);
                remark.setReason("For Filing Petition Admission");
                remark.setDate(LocalDate.now());
                remark.setCreatedBy("SYSTEM");
                remarkRepository.save(remark);

            }

            AdmissionDto admissionDto = applicationDto.getAdmission();
            admissionDto.setReferenceNumber(admission.getReferenceNumber());

            caseFiledProducer.sendCase(applicationDto);

//            eventPublisher.publishAdmissionCreated(admission.getReferenceNumber(), applicationDto);

            return admission;

        } catch (Exception e) {
            throw new JotException("Error filing case: " + e.getMessage());
        }
    }



}
