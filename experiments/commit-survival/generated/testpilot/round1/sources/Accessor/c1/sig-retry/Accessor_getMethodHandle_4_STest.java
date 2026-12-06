package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getMethodHandle()}.
 */
public class Accessor_getMethodHandle_4_STest {

    // Simple class used for reflection in the test
    private static class Sample {
        private String greet(String name) {
            return "Hello, " + name;
        }
    }

    @Test
    public void testGetMethodHandle() throws Throwable {
        // Obtain the private method via reflection
        Method method = Sample.class.getDeclaredMethod("greet", String.class);
        method.setAccessible(true);

        // Create a MethodHandle for the method
        MethodHandle mh = MethodHandles.lookup().unreflect(method);

        // Build an Accessor instance using the constructor that the library provides.
        // The first argument (Field) is null because this Accessor represents a method.
        // The remaining arguments are only needed for the Accessor's internal bookkeeping;
        // they do not affect the behaviour we are testing.
        Accessor accessor = new Accessor(
                null,                     // Field – not applicable for a method
                mh,                       // MethodHandle we just created
                method.getName(),         // Name of the member
                method.getReturnType().getName(), // Return type name (any string works)
                false,                    // isGetter – not relevant here
                false                     // isSetter – not relevant here
        );

        // First call – should return a non‑null MethodHandle
        MethodHandle handle1 = accessor.getMethodHandle();
        assertNotNull("MethodHandle should not be null on first call", handle1);

        // Second call – the Accessor caches the handle, so the same instance should be returned
        MethodHandle handle2 = accessor.getMethodHandle();
        assertSame("MethodHandle should be cached and identical on subsequent calls", handle1, handle2);

        // Use the handle to invoke the method and verify the result
        Sample sample = new Sample();
        Object result = handle1.invoke(sample, "World");
        assertEquals("Hello, World", result);
    }
}
