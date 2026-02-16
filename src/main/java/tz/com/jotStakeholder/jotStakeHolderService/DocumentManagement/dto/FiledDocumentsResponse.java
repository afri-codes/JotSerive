package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class FiledDocumentsResponse {

    private String referenceNumber;
    private List<FileResponse> files = new ArrayList<>();

}
