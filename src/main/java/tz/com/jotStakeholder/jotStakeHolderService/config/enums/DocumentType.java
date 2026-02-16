package tz.com.jotStakeholder.jotStakeHolderService.config.enums;

public enum DocumentType {
    ADMISSION_DOCUMENT("admission document"),
    REPLY_SUBMISSION("reply submission");

    private final String displayName;

    DocumentType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
