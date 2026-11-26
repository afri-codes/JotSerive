package tz.com.jotStakeholder.jotStakeHolderService.enums;

public enum AppealType {
    APPEAL_AGAINST_FINAL_DECISION("Appeal Against Final Decision"),
    APPEAL_AGAINST_INTERLOCUTORY_DECISION("Appeal Against Interlocutory Decision"), ;

    private final String displayName;

    AppealType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

}
