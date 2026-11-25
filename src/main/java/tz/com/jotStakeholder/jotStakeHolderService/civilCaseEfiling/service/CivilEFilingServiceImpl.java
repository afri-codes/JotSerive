package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.repositories.UploadRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.service.UserProfileService;
import tz.com.jotStakeholder.jotStakeHolderService.Events.AdmissionEventPublisher;
import tz.com.jotStakeholder.jotStakeHolderService.Events.CaseAdmissionEventPublisher;
import tz.com.jotStakeholder.jotStakeHolderService.FeignClientService.EfilingFeignClient;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.DocumentTypeFolderConfig;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.EsbRequestService;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.GovEsbHelper5;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.producers.CivilCaseFiledProducer;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ApplicationType.repository.ApplicationTypeRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.repository.CaseSubTypeRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.repository.CourtExemptionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.repository.CourtSubmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.repository.SubmissionTypeRepository;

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
    private final CaseAdmissionEventPublisher eventPublisher;
    private final ObjectMapper objectMapper;
    private AdmissionEventPublisher publisher;
    private final CivilCaseFiledProducer civilCaseFiledProducer;
    private final CivilRepository civilRepository;
    private final AdmissionRepository admissionRepository;
    private final ReplySubmissionRepository replySubmissionRepository;
    private final SubmissionTypeRepository submissionTypeRepository;
    private final CourtExemptionRepository courtExemptionRepository;
    private final CaseExemptionRepository caseExemptionRepository;
    private final ApplicationDetailsRepository applicationDetailRepository;
    private final AppealDetailsRepository appealDetailRepository;
    private final BillCostRepository billCostRepository;
    private final AppealTribunalRepository appealTribunalRepository;
    private final UploadRepository uploadRepository;
    private final AdmissionDocumentRepository admissionDocumentRepository;
    private final ReplyDocumentRepository replyDocumentRepository;
    private final DocumentTypeFolderConfig documentTypeFolderConfig;
    private final EfilingFeignClient efilingFeignClient;
    private final EcmsCaseRepository ecmsCaseRepository;
    private final MemorandumAppealRepository memorandumAppealRepository;
    private final AppealNoticeRepository appealNoticeRepository;
    private final AppealAffidavitRepository appealAffidavitRepository;
    private final UserProfileService userProfileService;
    private final AdmissionNatureRepository admissionNatureRepository;
    private final CourtSubmissionRepository courtSubmissionRepository;
    private final CaseSubTypeRepository caseSubTypeRepository;
    private final GovEsbHelper5 govEsbHelper;
    private final EsbRequestService esbRequestService;
    private final ApplicationTypeRepository applicationTypeRepository;
    private final NoticeApplicationRepository noticeApplicationRepository;
    private final ComplainantRepository complainantRepository;
    private final RespondentRepository respondentRepository;

    private static final Map<String, String> mimeTypesMap = new HashMap<>();
    private static final Map<String, String> fileExtenstionsMap = new HashMap<>();

    static {
        mimeTypesMap.put("pdf", "application/pdf");
        mimeTypesMap.put("png", "image/png");
        mimeTypesMap.put("jpg", "image/jpeg");
        mimeTypesMap.put("jpeg", "image/jpeg");
        mimeTypesMap.put("txt", "text/plain");
        fileExtenstionsMap.put("application/pdf", "pdf");
        fileExtenstionsMap.put("image/png", "png");
        fileExtenstionsMap.put("image/jpeg", "jpeg");
        fileExtenstionsMap.put("image/jpg", "jpeg");
        fileExtenstionsMap.put("text/plain", "txt");
    }


    @Override
    public Admission plaintCase(CivilPlaintDto civilPlaintDto) {
        try {
            Admission admission;

            if (civilPlaintDto.getAdmission() == null) {
                log.info("Starting application case processing for Admission");
                return null;
            } else {

                if (civilPlaintDto.getAdmission() == null) {
                    throw new JotException("Admission details must be provided.");
                }

                if (civilPlaintDto.getComplainant().isEmpty() && civilPlaintDto.getRespondent().isEmpty()) {
                    throw new JotException("At least one complainant or respondent must be provided.");
                }

                if (civilPlaintDto.getLegalPractitioner().isEmpty()) {
                    throw new JotException("At least one legal practitioner must be provided.");
                }


                admission = civilAdmissionService.admissionPlainServiceMethod(civilPlaintDto);
                civilCasePartiesService.addOrUpdateComplainants(civilPlaintDto.getComplainant(), admission, null);
                civilCasePartiesService.addOrUpdateRespondents(civilPlaintDto.getRespondent(), admission, null);
                civilLagalPractitionerService.addOrUpdateLegalRepresentatives(civilPlaintDto.getLegalPractitioner(), admission);

                Remark remark = new Remark();
                remark.setUuid(UUID.randomUUID());
                remark.setAdmission(admission);
                remark.setReason("For Filing Petition Admission");
                remark.setDate(LocalDate.now());
                remark.setCreatedBy("SYSTEM");
                remarkRepository.save(remark);

            }

            CaseAdmissionDto admissionDto = civilPlaintDto.getAdmission();
            admissionDto.setReferenceNo(admission.getReferenceNumber());

            civilCaseFiledProducer.sendPlaintCase(civilPlaintDto);

            return admission;

        } catch (Exception e) {
            throw new JotException("Error filing case: " + e.getMessage());
        }
    }













}
