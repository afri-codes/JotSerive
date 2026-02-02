package tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.BaseModel;

@Entity
@Table(name = "stakeholder_reply_documents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReplyDocument extends BaseModel {


  @Column(nullable = false, length = 255)
  private String name;

  @Column(nullable = false, length = 255)
  private String file;

  @Column(nullable = false, length = 255)
  private String path;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "admission_id", foreignKey = @ForeignKey(name = "reply_documents_admission_id_foreign"))
  private Admission admission;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "reply_id", foreignKey = @ForeignKey(name = "reply_documents_reply_id_foreign"))
  private ReplySubmission reply;


}
