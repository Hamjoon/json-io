package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link Accessor#isMethod()} method.
 */
public class Accessor_isMethod_5_SBTest {

    @Test
    public void testIsMethod() throws Exception {
        // Create an instance of Accessor using its no‑arg constructor.
        // (If Accessor does not have a public no‑arg constructor, we use reflection to access it.)
        Accessor accessor = (Accessor) Accessor.class.getDeclaredConstructor().newInstance();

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
