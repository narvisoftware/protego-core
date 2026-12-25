package app.narvi.protego;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import app.narvi.protego.permission.Permission;

public interface PolicyRulesProvider {

  <P extends Permission> VotingPolicyRulesCollection collect(P permission);

  public static class VotingPolicyRulesCollection<PR extends PolicyRule> {
    private Collection<PR> votingPolicyRules = new ArrayList<>();
    //key = skipped class, value = reason why is skipped
    private Map<Class<? extends PolicyRule>, String> incompatiblePolicyRules = new LinkedHashMap<>();

    public Collection<? extends PolicyRule> getVotingPolicyRules() {
      return votingPolicyRules;
    }

    public void addVotingPolicyRules(PR votingPolicyRules) {
      this.votingPolicyRules.add(votingPolicyRules);
    }

    public void addIncompatiblePolicyRules(Class<? extends PolicyRule> policyRuleClass, String reason) {
      incompatiblePolicyRules.put(policyRuleClass, reason);
    }

    public Map<Class<? extends PolicyRule>, String> getIncompatiblePolicyRules() {
      return incompatiblePolicyRules;
    }

    public void setIncompatiblePolicyRules(
        Map<Class<? extends PolicyRule>, String> incompatiblePolicyRules) {
      this.incompatiblePolicyRules = incompatiblePolicyRules;
    }
  }

}