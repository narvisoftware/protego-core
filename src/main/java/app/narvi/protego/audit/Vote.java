package app.narvi.protego.audit;

import java.util.ArrayList;
import java.util.List;

import app.narvi.protego.PolicyRule;
import app.narvi.protego.permission.PermissionDecision;

public class Vote<PR extends PolicyRule> {

  private PermissionDecision permissionDecision;
  private Class<PR> policyRuleClass;

  public Vote(PermissionDecision permissionDecision, Class<PR> policyRuleClass) {
    this.permissionDecision = permissionDecision;
    this.policyRuleClass = policyRuleClass;
  }

  public PermissionDecision getPermissionDecision() {
    return permissionDecision;
  }

  public Class<PR> getPolicyRule() {
    return policyRuleClass;
  }

}
