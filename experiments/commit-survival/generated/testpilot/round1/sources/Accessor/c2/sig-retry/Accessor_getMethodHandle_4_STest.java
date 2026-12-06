package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Method;

/**
 * Fixed test for {@link Accessor#getMethodHandle()}.
 *
 * The original test attempted to use a non‑existent constructor
 * {@code new Accessor(Method)}.  The actual {@code Accessor} class
 * provides a constructor with the following signature:
 *
 * <pre>
 * Accessor(Field field,
 *          MethodHandle handle,
 *          String name,
 *          String declaringClassName,
 *          boolean isGetter,
 *          boolean isSetter)
 * </pre>
 *
 * For a method‑based accessor we can pass {@code null} for the {@code Field}
 * and the {@code MethodHandle} (the handle will be created lazily).  The
 * remaining arguments describe the method name, its declaring class and
 * indicate that it is a getter (not a setter).
 */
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

        // The Accessor constructor expects several arguments; we provide the
        // minimal information required for a method‑based accessor.
        Accessor accessor = new Accessor(
                null,                                 // no Field backing this accessor
                null,                                 // no pre‑computed MethodHandle
                method.getName(),                     // method name ("getValue")
                method.getDeclaringClass().getName(), // declaring class name
                true,                                 // isGetter
                false                                 // isSetter
        );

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
