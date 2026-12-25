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
    private Map<Class<? extends PolicyRule>, String> skippedPolicyRules = new LinkedHashMap<>();

    public Collection<? extends PolicyRule> getVotingPolicyRules() {
      return votingPolicyRules;
    }

    public void addVotingPolicyRules(PR votingPolicyRules) {
      this.votingPolicyRules.add(votingPolicyRules);
    }

    public void addUnableToVotePolicyRules(Class<? extends PolicyRule> policyRuleClass, String raeson) {
      skippedPolicyRules.put(policyRuleClass, raeson);
    }

    public Map<Class<? extends PolicyRule>, String> getSkippedPolicyRules() {
      return skippedPolicyRules;
    }

    public void setSkippedPolicyRules(
        Map<Class<? extends PolicyRule>, String> skippedPolicyRules) {
      this.skippedPolicyRules = skippedPolicyRules;
    }
  }

}