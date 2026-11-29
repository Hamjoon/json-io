package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Tests the {@link Accessor#getMethodHandle()} method.
 */
public class Accessor_getMethodHandle_4_STest {

    // Simple class used for reflection
    public static class Sample {
        public String greet(String name) {
            return "Hello " + name;
        }
    }

    /**
     * Returns a default value for the given type (used for constructor arguments that we do not care about).
     */
    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) return false;
        if (type == byte.class)    return (byte) 0;
        if (type == short.class)   return (short) 0;
        if (type == int.class)     return 0;
        if (type == long.class)    return 0L;
        if (type == char.class)    return '\0';
        if (type == float.class)   return 0f;
        if (type == double.class)  return 0d;
        throw new IllegalArgumentException("Unsupported primitive type: " + type);
    }

    @Test
    public void testGetMethodHandle() throws Throwable {
        // Obtain the Method object for Sample#greet(String)
        Method method = Sample.class.getMethod("greet", String.class);

        // Find a constructor of Accessor that has a Method as its first parameter.
        Constructor<?> ctor = null;
        for (Constructor<?> c : Accessor.class.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length > 0 && params[0] == Method.class) {
                ctor = c;
                break;
            }
        }
        assertNotNull("No suitable Accessor constructor found", ctor);

        // Make the constructor accessible and build the argument list.
        ctor.setAccessible(true);
        Object[] args = new Object[ctor.getParameterCount()];
        args[0] = method; // first argument is the Method we want to wrap
        for (int i = 1; i < args.length; i++) {
            args[i] = defaultValue(ctor.getParameterTypes()[i]);
        }

        // Create the Accessor instance.
        Accessor accessor = (Accessor) ctor.newInstance(args);

        // First call – should create and return a non‑null MethodHandle
        MethodHandle mh1 = accessor.getMethodHandle();
        assertNotNull("MethodHandle should not be null on first call", mh1);

        // Invoke the handle and verify the result
        Sample sample = new Sample();
        Object result = mh1.invoke(sample, "World");
        assertEquals("Hello World", result);

        // Second call – should return the same cached MethodHandle instance
        MethodHandle mh2 = accessor.getMethodHandle();
        assertSame("MethodHandle should be cached and identical on subsequent calls", mh1, mh2);
    }
}
