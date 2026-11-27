package tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

public record AssignmentAckDto(
          String title,
          String name,
          LocalDate assignmentDate,
          Boolean status
) {
//    private String caseReference;
//    private LocalDate assignmentDate;
//    private List<AssignmentNameAckDto> assignmentNameAckDtos;
}
