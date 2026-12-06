package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getMethodHandle()}.
 */
public class Accessor_getMethodHandle_4_SDTest {

    // Simple class used for reflection in the test
    private static class Sample {
        public String greet(String name) {
            return "Hello " + name;
        }
    }

    @Test
    public void testGetMethodHandle() throws Throwable {
        // Obtain the Method object for Sample#greet(String)
        Method method = Sample.class.getMethod("greet", String.class);
        // Create the Accessor wrapping that method
        Accessor accessor = new Accessor(method);

        // Retrieve the MethodHandle
        MethodHandle handle = accessor.getMethodHandle();

        // Verify that a non‑null MethodHandle is returned
        assertNotNull("MethodHandle should not be null for a public method", handle);

        // Invoke the handle on a Sample instance and verify the result
        Sample instance = new Sample();
        Object result = handle.invoke(instance, "World");
        assertEquals("Hello World", result);
    }
}
