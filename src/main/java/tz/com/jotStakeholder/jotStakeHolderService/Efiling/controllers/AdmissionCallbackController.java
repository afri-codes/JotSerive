package tz.com.jotStakeholder.jotStakeHolderService.Efiling.controllers;


import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.AdmissionStatusCallbackDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Remark;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.RemarkRepository;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.CustomApiResponse;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/callbacks")
@RequiredArgsConstructor
@Slf4j
public class AdmissionCallbackController {

    private final AdmissionRepository admissionRepository;
    private final RemarkRepository remarkRepository;

    @PostMapping("/admission-status")
    public CustomApiResponse callBackStatus(@Valid @RequestBody AdmissionStatusCallbackDto dto) {
     log.info("call back data:{}",dto.getCaseReference());
        if (dto.getReferenceNumber() == null) {
            throw new JotException("Reference number is required");
        }
        Admission admission = admissionRepository
                .findByReferenceNumber(dto.getReferenceNumber())
                .orElseThrow(() -> new RuntimeException(
                        "Admission not found with reference number: " + dto.getReferenceNumber()
                ));

        admission.setLabel(Labels.valueOf(dto.getStatus().toString().toUpperCase()));
        admission.setCaseReference(dto.getCaseReference());
        admissionRepository.save(admission);
        Remark remark = new Remark();
        remark.setUuid(UUID.randomUUID());
        remark.setAdmission(admission);
        remark.setReason(dto.getReason() != null ? dto.getReason() : dto.getStatus().toString());
        remark.setDate(LocalDate.now());
        remark.setCreatedBy("SYSTEM");
        remarkRepository.save(remark);

        return CustomApiResponse.ok("Admission status updated successfully", admission);
    }

}
