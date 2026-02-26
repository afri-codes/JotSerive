package tz.com.jotStakeholder.jotStakeHolderService.config.enums;


public enum PartyRole {
  complainant("applicant"),
  respondent("respondent");


  private final String displayName;

  PartyRole(String displayName) {
    this.displayName = displayName;
  }

  public String getDisplayName() {
    return displayName;
  }
}
