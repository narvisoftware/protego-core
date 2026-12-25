package app.narvi.protego.audit;

import static app.narvi.protego.permission.PermissionDecision.PolicyRuleDecision.DENY;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.google.common.collect.ImmutableMap;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.spi.LoggingEventBuilder;

import app.narvi.protego.PolicyRule;
import app.narvi.protego.permission.Permission;
import app.narvi.protego.permission.PermissionDecision.PolicyRuleDecision;

public class LoggingAuditProvider<P extends Permission, PR extends PolicyRule> implements
    AuditProvider<P, PR> {

  private static final Logger log = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  public static String LOG_TYPE = "logType";
  public static String LOG_TYPE_VALUE = "BluewhaeAuditProvider";
  public static String PERMISSION_CLASS = "permissionClass";
  public static String PROTECTED_RESOURCE_CLASS = "protectedResourceClass";
  public static String PROTECTED_RESOURCE_JSON = "protectedResourceJson";
  public static String PERMISSION_ACTION = "permissionAction";
//  public static String CURRENT_SUBJECT = "currentSubject";
  public static String CALLING_METHODS = "callingMethods";
  public static String POLICY_RULES = "policyRules";
  public static String SUMMARY = "summary";
  public static String EVALUATION_DECISION = "evaluationDecision";

//  public abstract String getCurrentSubjectIdentification();

  @Override
  public void audit(
      P permission,
      Votes votes,
      List<String> callingStackFrames) {

    Map<String, Object> logElements = new LinkedHashMap<>();
    String message = votes.getDecision() + " was voted for " + permission;

    logElements.put(EVALUATION_DECISION, votes.getDecision());
    logElements.put(PERMISSION_CLASS, permission.getClass().getSimpleName());
    if (permission.getProtectedResource() != null) {
      logElements.put(PROTECTED_RESOURCE_JSON, permission.resourceAsPropertiesMap());
      logElements.put(PROTECTED_RESOURCE_CLASS, permission.getProtectedResource().getClass().getSimpleName());
    }
    logElements.put(PERMISSION_ACTION, permission.getAction());
//    logElements.put(CURRENT_SUBJECT, getCurrentSubjectIdentification());

    Map<String, String> mapCallingStackFrames = new LinkedHashMap<>();
    for (int a = 0; a < callingStackFrames.size(); a++) {
      String aStackFrame = callingStackFrames.get(a);
      mapCallingStackFrames.put("frame " + (a + 1), aStackFrame);
    }
    logElements.put(CALLING_METHODS, mapCallingStackFrames);

    List<VoteDescription> votedRules = collectVotes(votes);

    Map summary = new LinkedHashMap();
    for (VoteDescription vote : votedRules) {
      summary.put(vote.getPolicyRuleClass().getSimpleName(), vote.getPolicyRuleDecision().name());
    }
    logElements.put(SUMMARY, summary);

    logElements.put(POLICY_RULES, votedRules);

    LoggingEventBuilder logBuilder;
      if (votes.getDecision() == DENY) {
        logBuilder = log.atInfo();
      } else {
        logBuilder = log.atTrace();
      }

    for (Entry<String, Object> logElement : logElements.entrySet()) {
      logBuilder.addKeyValue(logElement.getKey(), logElement.getValue());
    }
    logBuilder.setMessage(message);
    logBuilder.addKeyValue(LOG_TYPE, LOG_TYPE_VALUE);
    logBuilder.log();
  }


  public List<VoteDescription> collectVotes(Votes votes) {
    List<VoteDescription> voteDescriptions = new ArrayList<>();
    for (Vote<? extends PolicyRule> aVote : votes.getVotes()) {
      VoteDescription aVoteDescription = new VoteDescription();
      aVoteDescription.setPolicyRuleClass(aVote.getPolicyRule());
      aVoteDescription.setPolicyRuleDecision(aVote.getPermissionDecision().getDecision());
      aVoteDescription.setReason(aVote.getPermissionDecision().getReasonDescription());
      voteDescriptions.add(aVoteDescription);
    }
    return voteDescriptions;
  }

  @Data
  public static class VoteDescription {
    private Class<? extends PolicyRule> policyRuleClass;
    private PolicyRuleDecision policyRuleDecision;
    private String reason;
  }

}
