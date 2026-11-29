package tz.com.jotStakeholder.jotStakeHolderService.config.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Labels {
  NEW("New"),
  ADMITTED("Admitted"),
  REJECTED("Rejected"),
  PENDING("Pending"),
  RETURNED("Returned"),
  APPROVED("Approved"),
  BILL_PENDING("Bill Pending"),
  REGISTERED("Registered"),
  DECIDED("Decided"),
  DRAFT("Draft"),
  REPLIED("Replied"),
  RESUBMITTED("Resubmitted"),
  FILED("Filed"),
  NOTICE_RETURNED("Notice Returned"),
  MEMORANDUM_SUBMITTED("Memorandum Submitted"),
  APPEAL_ADMITTED("Appeal Admitted"),
  FORWARDED_MEMORANDUM("Forwarded Memorandum"),
  APPLICATION_ADMITTED("Application Admitted"),
   ASSIGNED("Assigned");



  private final String displayName;

  Labels(String displayName) {
    this.displayName = displayName;
  }

  public String getDisplayName() {
    return displayName;
  }

  // Accept both the enum name ("REGISTERED") and the display name ("Registered")
  @JsonCreator
  public static Labels fromValue(String value) {
    if (value == null) {
      return null;
    }
    for (Labels label : values()) {
      if (label.name().equalsIgnoreCase(value.trim()) || label.displayName.equalsIgnoreCase(value.trim())) {
        return label;
      }
    }
    throw new IllegalArgumentException("Unknown label: " + value);
  }
}
