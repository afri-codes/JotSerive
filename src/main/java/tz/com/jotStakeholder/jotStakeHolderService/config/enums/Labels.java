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
}
