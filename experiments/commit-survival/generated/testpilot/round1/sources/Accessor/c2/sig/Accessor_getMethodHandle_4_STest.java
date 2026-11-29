package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Method;

public class Accessor_getMethodHandle_4_STest {

    /** Simple class used to obtain a Method for testing. */
    private static class Sample {
        private int getValue() {
            return 42;
        }
    }

    @Test
    public void testGetMethodHandle() throws Throwable {
        // Arrange: obtain the private method and create an Accessor for it.
        Sample sample = new Sample();
        Method method = Sample.class.getDeclaredMethod("getValue");
        method.setAccessible(true);
        Accessor accessor = new Accessor(method);

        // Act: retrieve the MethodHandle and invoke it.
        MethodHandle handle = accessor.getMethodHandle();
        Object result = handle.invoke(sample);

        // Assert: the handle returns the expected value.
        assertEquals(42, result);

        // Also assert that the accessor caches the handle (same instance on repeated calls).
        MethodHandle secondHandle = accessor.getMethodHandle();
        assertSame(handle, secondHandle);
    }
}
