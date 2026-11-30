package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.BillCostDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.AdmissionExecutionMode;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.BillCost;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionExecutionModeRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.BillCostRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.service.CaseEFilingServiceImpl;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.ExecutionDto;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.service.CivilEFilingServiceImpl;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Admission ids are Long, so these helpers must look the admission up by its uuid column; findById
 * with a UUID is rejected by Hibernate.
 */
@ExtendWith(MockitoExtension.class)
class AdmissionLookupByUuidTest {

    @Mock private AdmissionRepository admissionRepository;
    @Mock private BillCostRepository billCostRepository;
    @Mock private AdmissionExecutionModeRepository admissionExecutionModeRepository;

    @InjectMocks private CivilEFilingServiceImpl civilService;
    @InjectMocks private CaseEFilingServiceImpl caseService;

    private Admission storedAdmission() {
        Admission admission = new Admission();
        when(admissionRepository.findByUuid(admission.getUuid())).thenReturn(Optional.of(admission));
        return admission;
    }

    private static BillCostDto bill(String particular) {
        BillCostDto dto = new BillCostDto();
        dto.setParticular(particular);
        return dto;
    }

    // ---------- CivilEFilingServiceImpl.addOrUpdateCaseExecution (civil executions) ----------

    @Test
    void civilExecutionIsSavedAgainstAdmissionFoundByUuid() {
        Admission admission = storedAdmission();
        ExecutionDto execution = new ExecutionDto();
        execution.setExecutionId("exec-1");

        civilService.addOrUpdateCaseExecution(List.of(execution), admission);

        ArgumentCaptor<AdmissionExecutionMode> saved = ArgumentCaptor.forClass(AdmissionExecutionMode.class);
        verify(admissionExecutionModeRepository).save(saved.capture());
        assertThat(saved.getValue().getAdmission()).isSameAs(admission);
        verify(admissionRepository, never()).findById(any());
    }

    @Test
    void civilExecutionWithUnknownAdmissionReportsTheUuid() {
        Admission admission = new Admission();
        when(admissionRepository.findByUuid(admission.getUuid())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> civilService.addOrUpdateCaseExecution(List.of(), admission))
                .isInstanceOf(JotException.class)
                .hasMessage("Admission not found for UUID: " + admission.getUuid());
    }

    // ---------- CaseEFilingServiceImpl.addOrUpdateBillCost ----------

    @Test
    void caseBillCostIsSavedAgainstAdmissionFoundByUuid() {
        Admission admission = storedAdmission();

        caseService.addOrUpdateBillCost(List.of(bill("Court fees"), bill("Travel")), admission);

        ArgumentCaptor<BillCost> saved = ArgumentCaptor.forClass(BillCost.class);
        verify(billCostRepository, org.mockito.Mockito.times(2)).save(saved.capture());
        assertThat(saved.getAllValues()).allSatisfy(b -> assertThat(b.getAdmission()).isSameAs(admission));
        assertThat(saved.getAllValues()).extracting(BillCost::getParticular).containsExactly("Court fees", "Travel");
        verify(admissionRepository, never()).findById(any());
    }

    @Test
    void caseBillCostWithUnknownAdmissionReportsTheUuid() {
        Admission admission = new Admission();
        when(admissionRepository.findByUuid(admission.getUuid())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> caseService.addOrUpdateBillCost(List.of(bill("Court fees")), admission))
                .isInstanceOf(JotException.class)
                .hasMessage("Admission not found for UUID: " + admission.getUuid());
        verify(billCostRepository, never()).save(any());
    }
}
