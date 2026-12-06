package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Method;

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

    @Test
    public void testGetMethodHandle() throws Throwable {
        // Obtain the Method object for Sample#greet(String)
        Method method = Sample.class.getMethod("greet", String.class);

        // Accessor does not expose a public constructor that takes a Method,
        // so we create an instance via reflection.
        Accessor accessor = (Accessor) Accessor.class
                .getDeclaredConstructor(Method.class)
                .newInstance(method);
        // make the constructor accessible if it is not public
        Accessor.class.getDeclaredConstructor(Method.class).setAccessible(true);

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
