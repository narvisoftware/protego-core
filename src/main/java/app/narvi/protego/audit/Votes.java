package app.narvi.protego.audit;

import static app.narvi.protego.permission.PermissionDecision.PolicyRuleDecision.DENY;
import static app.narvi.protego.permission.PermissionDecision.PolicyRuleDecision.PERMIT;

import java.util.HashSet;
import java.util.Set;

import app.narvi.protego.PolicyRule;
import app.narvi.protego.permission.PermissionDecision;
import app.narvi.protego.permission.PermissionDecision.PolicyRuleDecision;

public class Votes {

  private Set<Vote<? extends PolicyRule>> votes = new HashSet<>();

  public void add(PermissionDecision permissionDecision, Class<? extends PolicyRule> policyRule) {
    votes.add(new Vote(permissionDecision, policyRule));
  }
  public void add(Vote aVote) {
    votes.add(aVote);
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
    return DENY;
  }

  public Set<Vote<? extends PolicyRule>> getVotes() {
    return votes;
  }
}
