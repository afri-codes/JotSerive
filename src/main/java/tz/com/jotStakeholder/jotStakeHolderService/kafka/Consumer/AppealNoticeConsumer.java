package tz.com.jotStakeholder.jotStakeHolderService.kafka.Consumer;


import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.EcmsCallBacks.AppealNoticeCallbackDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.PartyDto;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.producers.GovesbProducer;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@AllArgsConstructor
public class AppealNoticeConsumer {
    private final AppealNoticeRepository appealNoticeRepository;
    private final ComplainantRepository complainantRepository;
    private final RespondentRepository respondentRepository;
    private final RemarkRepository remarkRepository;
    private final GovesbProducer govesbProducer;


    @KafkaListener(
            topics = "appeal-notice-topic",
            groupId = "stakeholder-service-group",
            containerFactory = "kafkaAppealNoticeListenerContainerFactory"
    )
    @Transactional
    public void consumeAppealNoticeCase(AppealNoticeCallbackDto message) {
        try {
            log.info("Received appeal Notice Details: appealNotice={}, complainant={}, respondent={}",
                    message.getAppealNoticeData().getNoticeNo(),
                    message.getComplainantData().get(0).getName(),
                    message.getRespondentData().get(0).getName()
            );
            AppealNotice appealNotice = new AppealNotice();
            appealNotice.setNoticeNo(message.getAppealNoticeData().getNoticeNo());
            appealNotice.setCourtId(message.getAppealNoticeData().getCourtId());
            appealNotice.setCaseSubtypeId(message.getAppealNoticeData().getCaseSubtypeId());
            appealNotice.setDistrictId(message.getAppealNoticeData().getDistrictId());
            appealNotice.setAppealCaseReference(message.getAppealNoticeData().getAppealCaseReference());
            appealNotice.setAppealName(message.getAppealNoticeData().getAppealName());
            appealNotice.setAppealReference(message.getAppealNoticeData().getAppealReference());
            appealNotice.setApprove(message.getAppealNoticeData().getApprove());
            appealNotice.setCaseReference(message.getAppealNoticeData().getCaseReference());
            appealNotice.setNoticeCode(message.getAppealNoticeData().getNoticeCode());
            appealNotice.setAdmittedMemorandum(message.getAppealNoticeData().getAdmittedMemorandum());
            appealNotice.setApplicationTypeId(message.getAppealNoticeData().getApplicationTypeId());
            appealNotice.setCourtSubmissionId(message.getAppealNoticeData().getCourtSubmissionId());
            appealNotice.setCaseRegisterId(message.getAppealNoticeData().getCaseRegisterId());
            appealNotice.setIsAdmitted(message.getAppealNoticeData().getIsAdmitted());
            appealNotice.setFeeExemption(message.getAppealNoticeData().getFeeExemption());
            appealNotice.setIsApplication(message.getAppealNoticeData().getIsApplication());
            appealNotice.setIsStay(message.getAppealNoticeData().getIsStay());
            appealNotice.setNoticeReference(message.getAppealNoticeData().getNoticeReference());
            appealNotice.setParticularsNotice(message.getAppealNoticeData().getParticularsNotice());
            appealNotice.setUrgentReason(message.getAppealNoticeData().getUrgentReason());
            appealNotice.setUrgency(message.getAppealNoticeData().getUrgency());
            appealNotice.setSubmittedToCoa(message.getAppealNoticeData().getSubmittedToCoa());
            appealNotice.setSubmitMemorandum(message.getAppealNoticeData().getSubmittMemorandum());
            appealNotice.setSubmissionDate(message.getAppealNoticeData().getSubmissionDate());
            appealNotice.setPublished(message.getAppealNoticeData().getPublished());
            appealNotice.setNoticeYear(message.getAppealNoticeData().getNoticeYear());
            appealNotice.setMemorandumToCoa(message.getAppealNoticeData().getMemorandumToCoa());
            appealNotice.setAppealReference(message.getAppealNoticeData().getAppealReference());
            appealNotice.setCreatedBy("System");
            appealNoticeRepository.save(appealNotice);

            List<Complainant> complainants = new ArrayList<>();
            List<Respondent> respondents = new ArrayList<>();
            if (message.getComplainantData() != null) {

                for (PartyDto dto : message.getComplainantData()) {

                    Complainant complainant = new Complainant();
                    complainant.setName(dto.getName());
                    complainant.setEmail(dto.getEmail());
                    complainant.setAddress(dto.getAddress());
                    complainant.setAppealNotice(appealNotice);
                    complainant.setAppearedAs(dto.getAppearedAs());
                    if (dto.getCountry() != null) {
                        complainant.setCountry(dto.getCountry().toString());
                    }
                    complainant.setInstitution(dto.getEntityName());
                    complainant.setMobile(dto.getTelephone());
                    complainant.setPostcode(dto.getPostcode());
                    complainant.setCreatedBy("System");
                    complainants.add(complainant);
                }
            }

            if (message.getRespondentData() != null) {
                for (PartyDto dto : message.getRespondentData()) {
                    Respondent respondent = new Respondent();
                    respondent.setName(dto.getName());
                    respondent.setEmail(dto.getEmail());
                    respondent.setAddress(dto.getAddress());
                    respondent.setAppealNotice(appealNotice);
                    respondent.setAppearedAs(dto.getAppearedAs());
                    if (dto.getCountry() != null) {
                        respondent.setCountry(dto.getCountry().toString());
                    }
                    respondent.setInstitution(dto.getEntityName());
                    respondent.setMobile(dto.getTelephone());
                    respondent.setPostcode(dto.getPostcode());
                    respondent.setCreatedBy("System");
                    respondents.add(respondent);
                }
            }

            if (!complainants.isEmpty()) {
                complainantRepository.saveAll(complainants);
            }
            if (!respondents.isEmpty()) {
                respondentRepository.saveAll(respondents);
            }

            govesbProducer.sendCoaNoticeDetails(message);

            Remark remark = new Remark();
            remark.setUuid(UUID.randomUUID());
            remark.setAppealNotice(appealNotice);
            remark.setReason("Appeal Notice received and processed successfully file Memorandum ");
            remark.setLabel(Labels.APPROVED);
            remark.setDate(LocalDate.now());
            remark.setCreatedBy("SYSTEM");
            remarkRepository.save(remark);
        } catch (Exception e) {
            log.error("Failed to process Kafka message", e);
        }
    }
}
