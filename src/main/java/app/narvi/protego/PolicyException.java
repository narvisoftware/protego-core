package app.narvi.protego;

import java.util.List;
import java.util.Map;

public class PolicyException extends RuntimeException {

  protected Object action;
  protected Object protectedResource;

  public PolicyException(String message, Object action, Object protectedResources) {
    super(message);
    this.action = action;
    this.protectedResource = protectedResources;
  }

  public PolicyException(String message, Object action, Object protectedResources, Throwable cause) {
    super(message, cause);
    this.action = action;
    this.protectedResource = protectedResource;
  }

  public PolicyException(String message) {
    super(message);
  }

  public PolicyException(String message, Throwable cause) {
    super(message, cause);
  }

  public Object getAction() {
    return action;
  }

  public boolean hasAction() {
    return action != null;
  }

  public Object getProtectedResource() {
    return protectedResource;
  }

  public boolean hasProtectedResources() {
    return !(protectedResource == null);
  }
}
