package tz.com.jotStakeholder.jotStakeHolderService.config.enums;


import io.swagger.v3.oas.annotations.media.Schema;


public enum AppearedAs {
  applicant("applicant"),
  respondent("respondent"),
  appellant("appellant"),
  defendant("defendant");


  private final String displayName;

  AppearedAs(String displayName) {
    this.displayName = displayName;
  }

  public String getDisplayName() {
    return displayName;
  }
}
