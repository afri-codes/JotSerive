package tz.com.jotStakeholder.jotStakeHolderService.config.enums;

public enum EventType {
    NOTICE_CREATED("Notice-Created"),
    MEMORANDUM_CREATED("Memorandum-Created");

    private final String displayName;

    EventType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
