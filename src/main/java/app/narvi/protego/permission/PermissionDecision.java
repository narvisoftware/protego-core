package app.narvi.protego.permission;

public class PermissionDecision {

  public enum PolicyRuleDecision {
    PERMIT,
    DENY,
    SKIPPED,
    INCOMPATIBLE_RULE,
    RULE_DISABLED
  }

  private PolicyRuleDecision policyRuleDecision;
  private String reasonDescription;

  public PermissionDecision(PolicyRuleDecision policyRuleDecision, String reasonDescription) {
    if (policyRuleDecision == null) {
      throw new NullPointerException("The chosen decision cannot be null!");
    }
    this.policyRuleDecision = policyRuleDecision;
    this.reasonDescription = reasonDescription;
  }

  public static PermissionDecisionBuilder with(PolicyRuleDecision policyRuleDecision) {
    return new PermissionDecisionBuilder(policyRuleDecision);
  }

  public PolicyRuleDecision getDecision() {
    return policyRuleDecision;
  }

  public String getReasonDescription() {
    return reasonDescription;
  }

  public static class PermissionDecisionBuilder {

    private PolicyRuleDecision policyRuleDecision;

    private PermissionDecisionBuilder(PolicyRuleDecision policyRuleDecision) {
      this.policyRuleDecision = policyRuleDecision;
    }

    public PermissionDecision reason(String reasonDescription) {
      return new PermissionDecision(policyRuleDecision, reasonDescription);
    }

  }

}
