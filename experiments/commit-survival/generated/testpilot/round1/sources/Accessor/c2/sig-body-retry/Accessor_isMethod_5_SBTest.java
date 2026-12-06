package com.cedarsoftware.io.reflect;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests the {@link Accessor#isMethod()} method.
 */
public class Accessor_isMethod_5_SBTest {

    /**
     * Creates an {@link Accessor} instance without invoking any constructor.
     * This works even when {@code Accessor} does not expose a public or
     * no‑argument constructor.
     */
    private static Accessor newAccessorInstance() throws Exception {
        // Obtain the Unsafe instance via reflection (theUnsafe is a private static field).
        Field unsafeField = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        sun.misc.Unsafe unsafe = (sun.misc.Unsafe) unsafeField.get(null);

        // Allocate the object without calling a constructor.
        return (Accessor) unsafe.allocateInstance(Accessor.class);
    }

    @Test
    public void testIsMethod() throws Exception {
        // Obtain an Accessor instance without using a constructor.
        Accessor accessor = newAccessorInstance();

        // Access the private boolean field that backs the isMethod() result.
        Field isMethodField = Accessor.class.getDeclaredField("isMethod");
        isMethodField.setAccessible(true);

        // Verify that when the flag is true, isMethod() returns true.
        isMethodField.setBoolean(accessor, true);
        assertTrue("isMethod() should return true when the internal flag is true", accessor.isMethod());

        // Verify that when the flag is false, isMethod() returns false.
        isMethodField.setBoolean(accessor, false);
        assertFalse("isMethod() should return false when the internal flag is false", accessor.isMethod());
    }
}
