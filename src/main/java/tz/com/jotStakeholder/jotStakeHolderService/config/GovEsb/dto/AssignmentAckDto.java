package tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.dto;


import java.time.LocalDate;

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
