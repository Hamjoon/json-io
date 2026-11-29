package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getMethodHandle()}.
 */
public class Accessor_getMethodHandle_4_STest {

    // Simple class used for reflection.
    private static class Sample {
        public String greet(String name) {
            return "Hello " + name;
        }
    }

    @Test
    public void testGetMethodHandle() throws Throwable {
        // Obtain the Method object for Sample#greet(String)
        Method method = Sample.class.getMethod("greet", String.class);

        // Create an Accessor for that method
        Accessor accessor = new Accessor(method);

        // Retrieve the MethodHandle
        MethodHandle handle = accessor.getMethodHandle();

        // Verify that the handle is not null
        assertNotNull("MethodHandle should not be null", handle);

        // Invoke the handle and verify the result
        Sample instance = new Sample();
        Object result = handle.invoke(instance, "World");
        assertEquals("Hello World", result);
    }
}
