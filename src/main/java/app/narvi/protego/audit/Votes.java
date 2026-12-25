package app.narvi.protego.audit;

import static app.narvi.protego.permission.PermissionDecision.PolicyRuleDecision.ABSTAIN;
import static app.narvi.protego.permission.PermissionDecision.PolicyRuleDecision.DENY;
import static app.narvi.protego.permission.PermissionDecision.PolicyRuleDecision.PERMIT;

import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import app.narvi.protego.PolicyRule;
import app.narvi.protego.permission.PermissionDecision;
import app.narvi.protego.permission.PermissionDecision.PolicyRuleDecision;

public class Votes {

  private Set<Vote<? extends PolicyRule>> votes = new HashSet<>();
  private Map<Class<? extends PolicyRule>, String> skippedPolicyRules = new LinkedHashMap<>();


  public void add(PermissionDecision permissionDecision, PolicyRule policyRule) {
    votes.add(new Vote(permissionDecision, policyRule));
  }

  public PolicyRuleDecision getDecision() {
    boolean hasPermit = false;
    boolean hasDeny = false;
    for(Vote<? extends PolicyRule> vote : votes) {
      if(vote.getPermissionDecision().getDecision() == PERMIT) {
        hasPermit = true;
      }
      if(vote.getPermissionDecision().getDecision() == DENY) {
        hasDeny = true;
      }
    }
    if (hasPermit) {
      return PERMIT;
    }
    if (hasDeny) {
      return DENY;
    }
    return ABSTAIN;
  }

  public Set<Vote<? extends PolicyRule>> getVotes() {
    return votes;
  }

  public Map<Class<? extends PolicyRule>, String> getSkippedPolicyRules() {
    return skippedPolicyRules;
  }
}
