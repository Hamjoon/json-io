package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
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

        // Create a MethodHandle for the method
        MethodHandle methodHandle = MethodHandles.lookup().unreflect(method);

        // Construct the Accessor. For a method accessor the Field argument is null.
        // The constructor signature is:
        // Accessor(Field field, MethodHandle handle, String name, String type,
        //          boolean isGetter, boolean isSetter)
        Accessor accessor = new Accessor(
                null,                                 // no backing field
                methodHandle,                         // the method handle we just created
                method.getName(),                     // method name
                method.getReturnType().getName(),     // return type name
                false,                                // not a getter
                false                                 // not a setter
        );

        // Retrieve the MethodHandle from the Accessor
        MethodHandle handle = accessor.getMethodHandle();

        // Verify that a non‑null MethodHandle is returned
        assertNotNull("MethodHandle should not be null for a public method", handle);

        // Invoke the handle on a Sample instance and verify the result
        Sample instance = new Sample();
        Object result = handle.invoke(instance, "World");
        assertEquals("Hello World", result);
    }
}
