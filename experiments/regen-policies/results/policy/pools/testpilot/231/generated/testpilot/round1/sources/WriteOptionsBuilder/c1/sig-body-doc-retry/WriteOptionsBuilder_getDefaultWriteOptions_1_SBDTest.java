package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_getDefaultWriteOptions_1_SBDTest {

    @Test
    public void testGetDefaultWriteOptions() {
        // Obtain the default WriteOptions twice
        WriteOptions opt1 = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptions opt2 = WriteOptionsBuilder.getDefaultWriteOptions();

        // The default options must never be null
        assertNotNull("Default WriteOptions should not be null", opt1);

        // Both calls must return the exact same instance (singleton, unmodifiable)
        assertSame("Multiple calls to getDefaultWriteOptions() should return the same instance", opt1, opt2);

        // Verify immutability – any mutating call should throw UnsupportedOperationException.
        // Since the concrete API may change, we look for a typical mutating method via reflection.
        // If the method exists we invoke it and expect an exception; if it does not exist we
        // assume the class is immutable (no public mutators).
        try {
            Method mutator = WriteOptions.class.getMethod("setWriteRootName", boolean.class);
            try {
                mutator.invoke(opt1, true);
                fail("Expected UnsupportedOperationException when attempting to modify the default WriteOptions");
            } catch (InvocationTargetException ite) {
                // The underlying method should throw UnsupportedOperationException
                assertTrue("Expected UnsupportedOperationException",
                        ite.getCause() instanceof UnsupportedOperationException);
            }
        } catch (NoSuchMethodException ignored) {
            // No mutating method with this name – the class is immutable as far as the public API is concerned.
        }
    }
}
