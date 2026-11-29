package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Tests the {@link Accessor#getMethodHandle()} method.
 */
public class Accessor_getMethodHandle_4_SBTest {

    // Simple class used to obtain a Method for the Accessor.
    public static class TestClass {
        public String hello(String name) {
            return "Hello " + name;
        }
    }

    @Test
    public void testGetMethodHandle() throws Exception {
        // Obtain the Method object for TestClass.hello(String)
        Method method = TestClass.class.getMethod("hello", String.class);

        // Use reflection to locate the Accessor constructor that accepts a Method.
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Method.class);
        ctor.setAccessible(true);

        // Create an Accessor instance wrapping the Method.
        Accessor accessor = ctor.newInstance(method);

        // Compute the expected MethodHandle directly via MethodHandles.lookup().
        MethodHandle expectedHandle = MethodHandles.lookup().unreflect(method);

        // Retrieve the MethodHandle from the Accessor.
        MethodHandle actualHandle = accessor.getMethodHandle();

        // Verify that the Accessor returns the same MethodHandle instance.
        assertThat("Accessor should return the exact MethodHandle created from the Method",
                actualHandle, Matchers.sameInstance(expectedHandle));
    }
}
