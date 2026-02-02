package tz.com.jotStakeholder.jotStakeHolderService.config.enums;

public enum Gender {
  Male("male"),
  Female("female");

  private final String displayName;

  Gender(String displayName) {
    this.displayName = displayName;
  }

  public String getDisplayName() {
    return displayName;
  }
}
