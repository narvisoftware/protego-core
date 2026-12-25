package app.narvi.protego.audit;

import java.util.ArrayList;
import java.util.List;

import app.narvi.protego.PolicyRule;
import app.narvi.protego.permission.PermissionDecision;

public class Vote<PR extends PolicyRule> {

  private PermissionDecision permissionDecision;
  private PR policyRule;

  Vote(PermissionDecision permissionDecision, PR policyRule) {
    this.permissionDecision = permissionDecision;
    this.policyRule = policyRule;
  }

  public PermissionDecision getPermissionDecision() {
    return permissionDecision;
  }

  public PR getPolicyRule() {
    return policyRule;
  }

}
