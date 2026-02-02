package tz.com.jotStakeholder.jotStakeHolderService.config.enums;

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
   ASSIGNED("Assigned");


  private final String displayName;

  Labels(String displayName) {
    this.displayName = displayName;
  }

  public String getDisplayName() {
    return displayName;
  }
}
