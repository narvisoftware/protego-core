package app.narvi.protego.permission;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.common.reflect.TypeToken;

import app.narvi.protego.permission.Permission;

public abstract class BasePermission<PR, A extends Enum, AC extends Object> implements Permission<PR, A, AC> {

  protected A action;
  protected PR protectedResource;
  protected AC[] additionalContext;

  TypeToken<A> actionType = new TypeToken<A>(getClass()) {};
  TypeToken<PR> protectedResourceType = new TypeToken<PR>(getClass()) {};

  public BasePermission(PR protectedResource, A action, AC... additionalContext) {
    this.action = action;
    this.protectedResource = protectedResource;
    this.additionalContext = additionalContext;
  }

  @Override
  public A getAction() {
    return action;
  }

  @Override
  public PR getProtectedResource() {
    return protectedResource;
  }

  @Override
  public List<AC> getAdditionalContext() {
    return List.of(additionalContext);
  }

  @Override
  public Map<String, String> resourceAsPropertiesMap() {
    Map<String, String> fieldMap = new HashMap<>();

    Class<?> prClass = getProtectedResource().getClass();

    // Iterate through all fields in the class hierarchy
    while (prClass != null && prClass != Object.class) {
      Field[] fields = prClass.getDeclaredFields();
      for (Field field : fields) {
        try {
          field.setAccessible(true);
          Object value = field.get(getProtectedResource());

          // Add field name and string representation of value
          String stringValue = (value == null) ? "null" : value.toString();
          fieldMap.put(field.getName(), stringValue);

        } catch (IllegalAccessException e) {
          // Skip fields that cannot be accessed
          fieldMap.put(field.getName(), "inaccessible");
        }
      }

      prClass = prClass.getSuperclass();
    }
    return fieldMap;
  }

}
