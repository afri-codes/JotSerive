package tz.com.jotStakeholder.jotStakeHolderService.config.enums;

public enum Qualifications {
  solicitor("solicitor"),
  state_attorney("state-attorney"),
  legal_representative("legal-representative");


  private final String displayName;

  Qualifications(String displayName) {
    this.displayName = displayName;
  }

  public String getDisplayName() {
    return displayName;
  }
}
