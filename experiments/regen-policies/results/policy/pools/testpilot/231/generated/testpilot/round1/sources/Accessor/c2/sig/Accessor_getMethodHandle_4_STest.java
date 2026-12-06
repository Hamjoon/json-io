package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Method;
import java.lang.reflect.Constructor;

/**
 * Tests for {@link Accessor#getMethodHandle()}.
 */
public class Accessor_getMethodHandle_4_STest {

    // Simple class used for reflection
    public static class Sample {
        public String greet(String name) {
            return "Hello " + name;
        }
    }

    @Test
    public void testGetMethodHandle() throws Exception {
        // Obtain the Method object for Sample#greet
        Method method = Sample.class.getMethod("greet", String.class);

        // Accessor does not have a public constructor, so use reflection to instantiate it.
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Method.class, boolean.class);
        ctor.setAccessible(true);
        // The second argument indicates whether this accessor is a getter; for a regular method we pass false.
        Accessor accessor = ctor.newInstance(method, false);

        // Verify that a MethodHandle is produced and is not null
        MethodHandle handle = accessor.getMethodHandle();
        assertNotNull("MethodHandle should not be null", handle);

        // Invoke the handle on a Sample instance and verify the result
        Sample sample = new Sample();
        Object result = handle.invoke(sample, "World");
        assertEquals("Hello World", result);
    }
}
