package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "stakeholder_bill_costs")
public class BillCost extends BaseModel {


    @Column(name = "attendance_date", nullable = false)
    private LocalDate attendanceDate;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String particular;

    @Column(nullable = false)
    private Double amount;

    @Column(nullable = true)
    private String attachment;

    @Column(nullable = true)
    private String path;

    @Column(nullable = false)
    private Boolean status = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    @JoinColumn(name = "civil_id")
    private Civil civil;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    @JoinColumn(name = "admission_id")
    private Admission admission;
}

