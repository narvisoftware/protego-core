package app.narvi.protego.permission;


import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface Permission<PR, A extends Enum, AC> {

  A getAction();

  PR getProtectedResource();

  List<AC> getAdditionalContext();

  Map<String, String> resourceAsPropertiesMap();
}
