package tz.com.jotStakeholder.jotStakeHolderService.Efiling.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.LegalPractitionerDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.UserDetailsBody;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.LegalPractitioner;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.LegalPractitionerRepository;
import tz.com.jotStakeholder.jotStakeHolderService.FeignClientService.EfilingFeignClient;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;

import java.util.List;
import java.util.UUID;


@Service
@AllArgsConstructor
@Slf4j
public class LagalPractitionerService {

    private final LegalPractitionerRepository legalPractitionerRepository;
    private final AdmissionRepository admissionRepository;
    private final EfilingFeignClient efilingFeignClient;
    private final AdmissionService admissionService;

    @Transactional
    public void addOrUpdateLegalRepresentatives(List<LegalPractitionerDto> dtos, Admission admission) {


        if (admission.getUuid() == null) {
            throw new JotException("Admission UUID cannot be null");
        }

        Admission persistedAdmission = admissionRepository.findByUuid(admission.getUuid()).orElseThrow(() ->
                        new JotException("Admission not found for UUID: " + admission.getId()));

        if (dtos == null || dtos.isEmpty()) {
            return;
        }

        for (LegalPractitionerDto dto : dtos) {

            if(dto.getNidaNumber() != null) {

                UserDetailsBody userDetailsBody = admissionService.extractEsbBody(
                        efilingFeignClient.getUserProfileByNidaNumber(dto.getNidaNumber()),
                        "Failed to get case details for reference " + dto.getNidaNumber()
                );

            }

            LegalPractitioner legalPractitioner = new LegalPractitioner();
            legalPractitioner.setUuid(UUID.randomUUID());
            legalPractitioner.setRollNumber(dto.getRollNumber());
            legalPractitioner.setFullname(dto.getFullName() );
            legalPractitioner.setQualification(dto.getQualification() != null ? dto.getQualification().toString() : null);
            legalPractitioner.setRepresenting(dto.getRepresenting() != null ? dto.getRepresenting().toString() : null);
            legalPractitioner.setPosition("POSITION");
            legalPractitioner.setAdmission(persistedAdmission);
            legalPractitioner.setCreatedBy("SYSTEM");
            legalPractitionerRepository.save(legalPractitioner);
        }
    }



}
