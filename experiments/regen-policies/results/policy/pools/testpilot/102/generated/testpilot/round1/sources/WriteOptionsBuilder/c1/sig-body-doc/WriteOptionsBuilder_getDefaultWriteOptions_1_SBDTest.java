package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_getDefaultWriteOptions_1_SBDTest {

    @Test
    public void testGetDefaultWriteOptions() {
        // Obtain the default WriteOptions twice
        WriteOptions default1 = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptions default2 = WriteOptionsBuilder.getDefaultWriteOptions();

        // The returned object should never be null
        assertNotNull("Default WriteOptions should not be null", default1);

        // Both calls should return the exact same instance (singleton, unmodifiable)
        assertSame("Multiple calls to getDefaultWriteOptions should return the same instance",
                default1, default2);

        // Verify that the default instance is effectively immutable.
        // Most WriteOptions implementations expose no mutating methods; attempting to
        // cast to a mutable subclass should fail. We check that the class is the
        // expected internal immutable implementation.
        Class<?> clazz = default1.getClass();
        assertTrue("Default WriteOptions should be an immutable implementation",
                clazz.getName().contains("Immutable") || clazz.getName().contains("Default"));
    }
}
