package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;

import static org.junit.Assert.*;

public class Accessor_getMethodHandle_4_SBDTest {

    @Test
    public void testGetMethodHandle() throws Exception {
        // Obtain a MethodHandle for a dummy method defined in this test class
        Method dummy = Accessor_getMethodHandle_4_SBDTest.class.getDeclaredMethod("dummyMethod");
        dummy.setAccessible(true);
        MethodHandle expectedHandle = MethodHandles.lookup().unreflect(dummy);

        // -----------------------------------------------------------------
        // Create an Accessor instance via reflection.
        // The Accessor class does not have a public no‑arg constructor,
        // therefore we locate any declared constructor, make it accessible,
        // and invoke it with default values (null / zero) for its parameters.
        // -----------------------------------------------------------------
        Constructor<?>[] ctors = Accessor.class.getDeclaredConstructors();
        assertTrue("Accessor must have at least one constructor", ctors.length > 0);

        Constructor<?> ctor = Arrays.stream(ctors)
                .min((c1, c2) -> Integer.compare(c1.getParameterCount(), c2.getParameterCount()))
                .orElseThrow(() -> new IllegalStateException("No constructor found"));
        ctor.setAccessible(true);

        Object[] args = createDefaultArguments(ctor.getParameterTypes());
        Accessor accessor = (Accessor) ctor.newInstance(args);

        // -----------------------------------------------------------------
        // Inject the MethodHandle into the private field 'methodHandle'
        // -----------------------------------------------------------------
        Field mhField = Accessor.class.getDeclaredField("methodHandle");
        mhField.setAccessible(true);
        mhField.set(accessor, expectedHandle);

        // Verify that getMethodHandle returns the injected handle
        assertSame("Accessor should return the injected MethodHandle",
                expectedHandle, accessor.getMethodHandle());

        // Set the field to null and verify that getMethodHandle returns null
        mhField.set(accessor, null);
        assertNull("Accessor should return null when no MethodHandle is set",
                accessor.getMethodHandle());
    }

    /**
     * Creates an argument array filled with default values suitable for the given
     * parameter types. Reference types receive {@code null}; primitive types receive
     * their zero/false equivalents.
     */
    private static Object[] createDefaultArguments(Class<?>[] paramTypes) {
        Object[] args = new Object[paramTypes.length];
        for (int i = 0; i < paramTypes.length; i++) {
            Class<?> p = paramTypes[i];
            if (!p.isPrimitive()) {
                args[i] = null;
            } else if (p == boolean.class) {
                args[i] = false;
            } else if (p == byte.class) {
                args[i] = (byte) 0;
            } else if (p == short.class) {
                args[i] = (short) 0;
            } else if (p == int.class) {
                args[i] = 0;
            } else if (p == long.class) {
                args[i] = 0L;
            } else if (p == char.class) {
                args[i] = '\0';
            } else if (p == float.class) {
                args[i] = 0f;
            } else if (p == double.class) {
                args[i] = 0d;
            } else {
                // Should never happen, but keep the compiler happy
                args[i] = null;
            }
        }
        return args;
    }

    // Dummy method used only to obtain a MethodHandle for testing
    private static void dummyMethod() {
        // no‑op
    }
}
