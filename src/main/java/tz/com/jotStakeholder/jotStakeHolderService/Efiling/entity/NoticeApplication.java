package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.w3c.dom.Text;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "stakeholder_appeal_notice_application")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NoticeApplication extends BaseModel {


    @NotNull
    @Column(name = "enabling_law", nullable = false, columnDefinition = "TEXT")
    private String enablingLaw;


    @NotNull
    @Column(name = "prayers", columnDefinition = "TEXT" , nullable = false)
    private String prayers;


//    @NotNull
//    @LookExist(
//            entity = AppealNotice.class,
//            fieldName = "id",
//            message = "Appeal notice does not exist"
//    )
    @Column(name = "appeal_notice_id", nullable = false)
    private UUID appealNoticeUuid;


}