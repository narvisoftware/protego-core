package app.narvi.protego;

import app.narvi.protego.permission.Permission;
import app.narvi.protego.permission.PermissionDecision;

public abstract class PolicyRule<P extends Permission> {

  protected final P permission;

  public PolicyRule(P permission) {
    this.permission = permission;
  }

  public P getPermission() {
    return permission;
  }

  public abstract PermissionDecision votePermission();

}