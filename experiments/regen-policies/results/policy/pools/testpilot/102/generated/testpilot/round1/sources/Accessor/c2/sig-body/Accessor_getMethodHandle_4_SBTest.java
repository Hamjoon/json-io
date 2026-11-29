package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Constructor;

/**
 * Tests the {@link Accessor#getMethodHandle()} method.
 */
public class Accessor_getMethodHandle_4_SBTest {

    @Test
    public void testGetMethodHandle() throws Exception {
        // Obtain a MethodHandle for a well‑known method (String.length())
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle expectedHandle = lookup.findVirtual(
                String.class,
                "length",
                MethodType.methodType(int.class));

        // Use reflection to locate a constructor that accepts a MethodHandle.
        // This works regardless of the constructor's visibility.
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(MethodHandle.class);
        ctor.setAccessible(true);
        Accessor accessor = ctor.newInstance(expectedHandle);

        // Verify that getMethodHandle() returns the exact handle supplied to the constructor.
        MethodHandle actualHandle = accessor.getMethodHandle();
        assertSame("Accessor should return the same MethodHandle that was supplied", expectedHandle, actualHandle);
    }
}
