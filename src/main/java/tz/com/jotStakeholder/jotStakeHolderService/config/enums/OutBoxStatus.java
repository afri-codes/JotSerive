package tz.com.jotStakeholder.jotStakeHolderService.config.enums;

public enum OutBoxStatus {
    SENT("Sent"),
    FAILED("Failed"),;

    private final String displayName;

    OutBoxStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
