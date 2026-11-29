package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Method;

/**
 * Tests the {@link Accessor#getMethodHandle()} method.
 */
public class Accessor_getMethodHandle_4_SBTest {

    // Simple class used to obtain a Method for the Accessor.
    public static class Sample {
        public String greet(String name) {
            return "Hello " + name;
        }
    }

    @Test
    public void testGetMethodHandle() throws Throwable {
        // Obtain the Method object for Sample#greet(String)
        Method method = Sample.class.getMethod("greet", String.class);
        assertNotNull("Method should be found", method);

        // Create an Accessor wrapping the method
        Accessor accessor = new Accessor(method);
        assertNotNull("Accessor should be created", accessor);

        // Retrieve the MethodHandle from the Accessor
        MethodHandle handle = accessor.getMethodHandle();
        assertNotNull("MethodHandle should not be null", handle);

        // Invoke the handle and verify the result
        Sample instance = new Sample();
        Object result = handle.invoke(instance, "World");
        assertEquals("Hello World", result);
    }
}
