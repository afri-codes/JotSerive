package tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentDto {
    private String title;
    private String name;
    private LocalDate assignmentDate;
    private Boolean status;
}

