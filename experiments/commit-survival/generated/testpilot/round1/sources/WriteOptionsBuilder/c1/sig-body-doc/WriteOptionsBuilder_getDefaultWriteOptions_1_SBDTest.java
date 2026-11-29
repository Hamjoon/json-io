package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link WriteOptionsBuilder#getDefaultWriteOptions()}.
 */
public class WriteOptionsBuilder_getDefaultWriteOptions_1_SBDTest {

    @Test
    public void testGetDefaultWriteOptions() {
        // Obtain the default WriteOptions twice.
        WriteOptionsBuilder.WriteOptions default1 = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptionsBuilder.WriteOptions default2 = WriteOptionsBuilder.getDefaultWriteOptions();

        // The returned object must never be null.
        assertNotNull("Default WriteOptions should not be null", default1);

        // The default instance must be a singleton – the same object each time.
        assertSame("Subsequent calls should return the same instance", default1, default2);

        // The default options are intended to be immutable.  Any attempt to modify
        // them should result in an UnsupportedOperationException.  The concrete
        // WriteOptions implementation does not expose mutators, but we can verify
        // immutability via reflection: all declared fields should be final.
        java.lang.reflect.Field[] fields = default1.getClass().getDeclaredFields();
        for (java.lang.reflect.Field f : fields) {
            // Skip synthetic fields that the compiler may generate.
            if (f.isSynthetic()) {
                continue;
            }
            // The field must be declared final; otherwise the default options could be altered.
            assertTrue(
                "Field '" + f.getName() + "' should be final in the default WriteOptions",
                java.lang.reflect.Modifier.isFinal(f.getModifiers())
            );
        }
    }
}
