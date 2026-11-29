package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_SDTest {

    @Test
    public void testGetDefaultReadOptions() {
        // Obtain the default ReadOptions instance twice
        ReadOptions defaultOptions1 = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions defaultOptions2 = ReadOptionsBuilder.getDefaultReadOptions();

        // The method should never return null
        assertNotNull("Default ReadOptions should not be null", defaultOptions1);

        // Subsequent calls should return the same (cached) instance
        assertSame("Default ReadOptions should be a singleton instance", defaultOptions1, defaultOptions2);

        // Verify that the default options are effectively immutable by attempting to modify a known mutable property.
        // Most ReadOptions implementations expose a setter for 'allowDuplicateKeys' or similar; if such a method exists,
        // it should either be absent or throw an exception. We use reflection to check for a public setter and ensure it
        // cannot be invoked without an exception.

        try {
            // Look for a public method named "setAllowDuplicateKeys" (common mutable property)
            java.lang.reflect.Method setter = defaultOptions1.getClass()
                    .getMethod("setAllowDuplicateKeys", boolean.class);
            // If the method exists, invoking it should throw an UnsupportedOperationException
            try {
                setter.invoke(defaultOptions1, true);
                fail("Invoking a mutating setter on the default ReadOptions should have thrown an exception");
            } catch (java.lang.reflect.InvocationTargetException ite) {
                assertTrue("Expected UnsupportedOperationException when mutating default ReadOptions",
                        ite.getCause() instanceof UnsupportedOperationException);
            }
        } catch (NoSuchMethodException ignored) {
            // No mutating setter exists – this is acceptable and indicates immutability.
        } catch (Exception e) {
            fail("Unexpected exception while testing immutability of default ReadOptions: " + e);
        }
    }
}
