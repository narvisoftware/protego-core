package app.narvi.protego.audit;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import app.narvi.protego.permission.Permission;
import app.narvi.protego.permission.PermissionDecision;
import app.narvi.protego.PolicyRule;

public interface AuditProvider<P extends Permission, PR extends PolicyRule> {

  void audit(P permission, Votes votes,  Map<Class<? super PolicyRule>, String> skippedPolicyRules, List<String> callingStackFrames);

}