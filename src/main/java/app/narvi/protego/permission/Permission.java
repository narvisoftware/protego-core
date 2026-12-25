package app.narvi.protego.permission;


public interface Permission<A extends Action, PR extends ProtectedResource, AC extends Iterable<?>> {

  A getAction();

  PR getProtectedResource();

  AC getAdditionalContext();

}
