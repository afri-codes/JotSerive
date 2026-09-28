package tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class AssignmentDto {
    private String title;
    private String name;
    private LocalDate assignmentDate;
    private Boolean status;
}

