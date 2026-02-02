package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReplyDocumentDto {

    private Long id;
    private String name;
    private String file;
    private String path;
    private Long admissionId;
    private Long replyId;
}