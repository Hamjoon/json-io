package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;

/**
 * Tests the {@link Accessor#getMethodHandle()} method.
 */
public class Accessor_getMethodHandle_4_SBTest {

    // Simple class used to obtain a MethodHandle for testing.
    public static class Dummy {
        public String greet(String name) {
            return "Hello " + name;
        }
    }

    @Test
    public void testGetMethodHandle() throws Exception {
        // Obtain the reflective Method for Dummy#greet
        Method method = Dummy.class.getMethod("greet", String.class);

        // Create a MethodHandle directly from the Method
        MethodHandle expectedHandle = MethodHandles.lookup().unreflect(method);

        // Construct an Accessor instance.
        // Accessor has a constructor that accepts a Method (the library does this);
        // if it is not public we make it accessible via reflection.
        Accessor accessor;
        try {
            accessor = new Accessor(method);
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Fallback: use the (possibly non‑public) constructor via reflection
            java.lang.reflect.Constructor<Accessor> ctor =
                    Accessor.class.getDeclaredConstructor(Method.class);
            ctor.setAccessible(true);
            accessor = ctor.newInstance(method);
        }

        // Verify that the handle returned by the accessor is the same as the one we built.
        MethodHandle actualHandle = accessor.getMethodHandle();

        // MethodHandle implements equals based on the underlying method and type,
        // so an equality check is sufficient.
        assertThat(actualHandle, Matchers.equalTo(expectedHandle));

        // Additionally, ensure the handle works as expected.
        Dummy dummy = new Dummy();
        String result = (String) actualHandle.invoke(dummy, "World");
        assertEquals("Hello World", result);
    }
}
