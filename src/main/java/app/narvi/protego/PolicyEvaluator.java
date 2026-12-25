package app.narvi.protego;

import static app.narvi.protego.permission.PermissionDecision.PolicyRuleDecision.PERMIT;
import static app.narvi.protego.permission.PermissionDecision.PolicyRuleDecision.SKIPPED;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import com.google.common.base.Splitter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import app.narvi.protego.PolicyRulesProvider.VotingPolicyRulesCollection;
import app.narvi.protego.audit.AuditServices;
import app.narvi.protego.audit.Votes;
import app.narvi.protego.permission.Permission;
import app.narvi.protego.permission.PermissionDecision;

public class PolicyEvaluator<PRP extends PolicyRulesProvider> {

  private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  private final Set<PRP> policyRulesProviders;

  private static PolicyEvaluator soleInstance;

  private PolicyEvaluator(Set<PRP> policyRulesProviders) {
    this.policyRulesProviders = Collections.unmodifiableSet(policyRulesProviders);
  }

  public static <PRP extends PolicyRulesProvider> void registerProviders(PRP... policyRulesProviders) {
    if (soleInstance != null) {
      throw new IllegalAPIUsageException("RulesCollection has already being set.");
    }
    if (policyRulesProviders == null || policyRulesProviders.length == 0) {
      throw new NullPointerException("At least one RulesCollection must be provided.");
    }

    soleInstance = new PolicyEvaluator(Set.of(policyRulesProviders));
  }

  public static void evaluatePermission(Permission permission) {
    if (!hasPermission(permission)) {
      throw new PolicyException("Action not permitted.", permission.getAction(), permission.getProtectedResource());
    }
  }

  public static boolean hasPermission(Permission permission) {
    if (soleInstance == null || soleInstance.policyRulesProviders == null) {
      throw new IllegalStateException("RulesCollection has not being initialized.");
    }
    if (permission == null) {
      throw new NullPointerException("Permission sent for evaluation cannot be null.");
    }
    Set<VotingPolicyRulesCollection> collectedPolicyRules
        = (Set<VotingPolicyRulesCollection>) soleInstance.policyRulesProviders
        .stream()
        .map(prp -> ((PolicyRulesProvider) prp).collect(permission))
        .collect(Collectors.toSet());

    Set<? extends PolicyRule> votingPolicyRules = (Set<? extends PolicyRule>)collectedPolicyRules.stream()
        .flatMap(vpr -> vpr.getVotingPolicyRules().stream())
        .collect(Collectors.toSet());

    Votes votes = new Votes();

    boolean permissionGranted = false;
    PolicyRule allowingAccessPolicyRule = null;
    for (PolicyRule aVotingPolicyRule : votingPolicyRules) {
      if (permissionGranted) {
        votes.add(PermissionDecision.with(SKIPPED)
                .reason(allowingAccessPolicyRule.getClass().getSimpleName() + " already voted " + PERMIT),
            aVotingPolicyRule);
        //skip voting (already PERMITTED)
        continue;
      }
      PermissionDecision permissionDecision = aVotingPolicyRule.votePermission();
      votes.add(permissionDecision, aVotingPolicyRule);
      if (permissionDecision.getDecision() == PERMIT) {
        permissionGranted = true;
        allowingAccessPolicyRule = aVotingPolicyRule;
      }
    }

    Map<Class<? extends PolicyRule>, String> skippedPolicyRules = new LinkedHashMap<>();
    for(VotingPolicyRulesCollection policyRulesCollection : collectedPolicyRules) {
      for(Entry<Class<? extends PolicyRule>, String> skippedRule : (Set<Entry<Class<? extends PolicyRule>, String>>)policyRulesCollection.getSkippedPolicyRules().entrySet()) {
        skippedPolicyRules.put(skippedRule.getKey(), skippedRule.getValue());
      }
    }


    AuditServices.getAuditProviders()
        .forEach(auditProvider -> auditProvider.audit(permission, votes, skippedPolicyRules, getCallingMethods()));
    return permissionGranted;
  }

  private static List<String> getCallingMethods() {
    StackTraceElement[] stackFrames = Thread.currentThread().getStackTrace();
    List<StackTraceElement> callingFrames = new ArrayList<>();
    for(StackTraceElement aStackFrame : stackFrames) {
      if(aStackFrame.getClassName().equals(PolicyEvaluator.class.getName())) {
        continue;
      }
      if(!aStackFrame.getClassName().startsWith("app.narvi.")) {
        continue;
      }
      callingFrames.add(aStackFrame);
    }

    List<String> callingMethods = new ArrayList<>();
    for(StackTraceElement callingFrame : callingFrames) {
      List<String> classPackages = Splitter.on('.')
          .trimResults()
          .omitEmptyStrings()
          .splitToList(callingFrame.getClassName());
      String simpleClassName = classPackages.get(classPackages.size() - 1);
      callingMethods.add(simpleClassName  + "." + callingFrame.getMethodName() + "()" +
          " (" + callingFrame.getFileName() + ":" +callingFrame.getLineNumber() + ")");
    }
    return callingMethods;
  }

  public static class IllegalAPIUsageException extends RuntimeException {

    public IllegalAPIUsageException(String message) {
      super(message);
    }
  }

}
