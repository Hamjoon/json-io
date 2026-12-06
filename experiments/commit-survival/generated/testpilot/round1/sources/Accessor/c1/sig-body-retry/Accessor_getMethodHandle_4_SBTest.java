package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the {@link Accessor#getMethodHandle()} method.
 */
public class Accessor_getMethodHandle_4_SBTest {

    @Test
    public void testGetMethodHandle() throws Exception {
        // Obtain a MethodHandle for a well‑known method (String.length())
        MethodHandle expectedHandle = MethodHandles.lookup()
                .findVirtual(String.class, "length", MethodType.methodType(int.class));

        Accessor accessor;

        // Try to use a constructor that directly accepts a MethodHandle (if it exists)
        try {
            Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(MethodHandle.class);
            ctor.setAccessible(true);
            accessor = ctor.newInstance(expectedHandle);
        } catch (NoSuchMethodException nsme) {
            // Fallback: use a no‑arg constructor (if present) and set the private field via reflection
            try {
                accessor = Accessor.class.getDeclaredConstructor().newInstance();
            } catch (NoSuchMethodException e) {
                // If there is no no‑arg constructor, allocate the instance without invoking any constructor
                // (this works on standard JVMs)
                try {
                    accessor = (Accessor) MethodHandles.lookup()
                            .findConstructor(Accessor.class, MethodType.methodType(void.class))
                            .invoke();
                } catch (Throwable t) {
                    // Wrap any Throwable (including Error) into a RuntimeException so the test can fail cleanly
                    throw new RuntimeException("Unable to instantiate Accessor via MethodHandle", t);
                }
            }

            // Set the private 'methodHandle' field directly
            Field mhField = Accessor.class.getDeclaredField("methodHandle");
            mhField.setAccessible(true);
            mhField.set(accessor, expectedHandle);
        }

        // Verify that getMethodHandle() returns the same handle we stored
        MethodHandle actualHandle = accessor.getMethodHandle();
        assertSame(
                "The MethodHandle returned by getMethodHandle() should be the one stored in the Accessor",
                expectedHandle,
                actualHandle
        );
    }
}
