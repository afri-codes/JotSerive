package tz.com.jotStakeholder.jotStakeHolderService.config.enums;

public enum Representations {
  defendant("defendant"),
  petitioner("petitioner"),
  plaintiff("plaintiff"),
  respondent("respondent");

  private final String displayName;

  Representations(String displayName) {
    this.displayName = displayName;
  }

  public String getDisplayName() {
    return displayName;
  }
}
