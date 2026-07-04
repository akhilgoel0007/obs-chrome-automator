package com.obs.annotation;

import java.lang.reflect.Method;

public class DelayedExecutor {
    public static Object execute(Object target, String methodName) {
        return execute(target, methodName, new Object[]{});
    }

    public static Object execute(Object target, String methodName, Object[] args) {
        try {
            Method method = findMethod(target, methodName, args);

            DelayedMethod delayed = method.getAnnotation(DelayedMethod.class);

            if (delayed != null && delayed.secs() > 0) {
                Thread.sleep(delayed.secs() * 1000L);
            }

            return method.invoke(target, args);
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    private static Method findMethod(Object target, String name, Object[] args) throws Exception {
        Method bestMatch = null;

        for (Method m : target.getClass().getMethods()) {
            if (m.getName().equals(name)) {
                Class<?>[] paramTypes = m.getParameterTypes();

                if (paramTypes.length == args.length) {
                    bestMatch = m;
                    break;
                }
            }
        }

        if (bestMatch == null) {
            throw new NoSuchMethodException("No method found: " + name);
        }

        return bestMatch;
    }
}
