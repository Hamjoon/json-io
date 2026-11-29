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

        // Accessor does not have a public constructor; use reflection to instantiate it.
        // The constructor signature in json‑io is (Method method, boolean isGetter)
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Method.class, boolean.class);
        ctor.setAccessible(true);
        Accessor accessor = ctor.newInstance(greetMethod, true);

        // The method handle should be non‑null
        MethodHandle handle = accessor.getMethodHandle();
        assertNotNull("MethodHandle should not be null for a public method", handle);

        // Invoke the handle and verify the result
        Sample instance = new Sample();
        String result = (String) handle.invokeExact(instance, "World");
        assertEquals("Hello World", result);
    }
}
