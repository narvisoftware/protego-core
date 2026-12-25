package app.narvi.protego.audit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class AuditServices {

  private static final List<AuditProvider> auditProviders = new ArrayList<>();

  public static void addProvider(AuditProvider auditProvider) {
    auditProviders.add(auditProvider);
  }

  public static Iterable<AuditProvider> getAuditProviders() {
    return Collections.unmodifiableList(auditProviders);
  }

}