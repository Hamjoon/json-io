package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Tests the {@link Accessor#getMethodHandle()} method.
 *
 * The original test attempted to use a non‑existent {@code Accessor(MethodHandle)} constructor,
 * which caused a {@code NoSuchMethodException}.  The {@code Accessor} class provides a
 * constructor that accepts a {@code java.lang.reflect.Method}.  By constructing the
 * {@code Accessor} with a {@code Method} and then obtaining the corresponding
 * {@code MethodHandle} via {@link MethodHandles.Lookup#unreflect(Method)} we can verify
 * that {@code getMethodHandle()} returns an equivalent handle.
 */
public class Accessor_getMethodHandle_4_SBTest {

    @Test
    public void testGetMethodHandle() throws Exception {
        // Obtain the reflective Method object for a well‑known method (String.length())
        Method lengthMethod = String.class.getMethod("length");

        // Create an Accessor instance using the constructor that accepts a Method.
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Method.class);
        ctor.setAccessible(true);
        Accessor accessor = ctor.newInstance(lengthMethod);

        // Build the expected MethodHandle via the lookup object.
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle expectedHandle = lookup.unreflect(lengthMethod);

        // Retrieve the handle from the Accessor.
        MethodHandle actualHandle = accessor.getMethodHandle();

        // Verify that the handles are equivalent.
        assertEquals("Accessor should return a MethodHandle equivalent to the one derived from the Method",
                     expectedHandle, actualHandle);
    }
}
