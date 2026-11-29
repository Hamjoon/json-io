package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Accessor_getMethodHandle_4_SDTest {

    // Simple class used for reflection
    public static class Sample {
        public String greet(String name) {
            return "Hello " + name;
        }
    }

    @Test
    public void testGetMethodHandle() throws Throwable {
        // Obtain the Method object for Sample#greet
        Method greetMethod = Sample.class.getMethod("greet", String.class);

        // Find a suitable Accessor constructor (the exact signature may vary between
        // json‑io versions).  We look for any constructor whose first parameter is a
        // java.lang.reflect.Method and then fill the remaining parameters with sensible
        // default values (false for booleans, null for reference types).
        Constructor<?> accessorCtor = null;
        for (Constructor<?> c : Accessor.class.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length > 0 && params[0] == Method.class) {
                accessorCtor = c;
                break;
            }
        }
        assertNotNull("No suitable Accessor constructor found", accessorCtor);
        accessorCtor.setAccessible(true);

        // Prepare arguments for the discovered constructor
        Object[] ctorArgs = new Object[accessorCtor.getParameterCount()];
        ctorArgs[0] = greetMethod;                     // the Method instance
        for (int i = 1; i < ctorArgs.length; i++) {
            Class<?> type = accessorCtor.getParameterTypes()[i];
            if (type == boolean.class) {
                ctorArgs[i] = false;                  // reasonable default for booleans
            } else {
                ctorArgs[i] = null;                   // fallback for any other reference type
            }
        }

        // Instantiate the Accessor
        Accessor accessor = (Accessor) accessorCtor.newInstance(ctorArgs);

        // The method handle should be non‑null
        MethodHandle handle = accessor.getMethodHandle();
        assertNotNull("MethodHandle should not be null for a public method", handle);

        // Invoke the handle and verify the result
        Sample instance = new Sample();
        String result = (String) handle.invokeExact(instance, "World");
        assertEquals("Hello World", result);
    }
}
