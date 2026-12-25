package app.narvi.protego.audit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AuditServiceProvider {

  private static final List<AuditProvider> auditProviders = new ArrayList<>();

  public static Iterable<AuditProvider> getAuditProviders() {
    return Collections.unmodifiableList(auditProviders);
  }

  public static void addAuditProvider(AuditProvider auditProvider) {
    auditProviders.add(auditProvider);
  }

}