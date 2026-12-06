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

        // The Accessor class does not have a constructor that takes only a Method.
        // It provides a constructor that takes a Method and a boolean indicating
        // whether the method is a getter.  Use that constructor via reflection.
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Method.class, boolean.class);
        ctor.setAccessible(true);

        // Create an Accessor instance wrapping the Method.
        // The boolean value (true) is arbitrary for this test – it only satisfies the
        // constructor signature.
        Accessor accessor = ctor.newInstance(method, true);

        // Compute the expected MethodHandle directly via MethodHandles.lookup().
        MethodHandle expectedHandle = MethodHandles.lookup().unreflect(method);

        // Retrieve the MethodHandle from the Accessor.
        MethodHandle actualHandle = accessor.getMethodHandle();

        // Verify that the Accessor returns a MethodHandle that is equal to the one
        // produced directly from the Method.  Using equalTo is safer than sameInstance
        // because the Accessor may create its own handle instance.
        assertThat("Accessor should return a MethodHandle equivalent to the one obtained via lookup",
                actualHandle, Matchers.equalTo(expectedHandle));
    }
}
