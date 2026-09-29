package tz.com.jotStakeholder.jotStakeHolderService.config.enums;

public enum DocumentType {
    ADMISSION_DOCUMENT("admission document"),
    REPLY_SUBMISSION("reply submission"),
    MEMORANDUM_DOCUMENT("memorandum document"),
    PROCEEDINGS_DOCUMENT("proceedings document"),
    COA_CIVIL_APPLICATION_DOCUMENT("coa civil application document"),
    DECISION_DOCUMENT("decision document");

    private final String displayName;

    DocumentType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
