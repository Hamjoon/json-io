package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_getDefaultWriteOptions_1_SBTest {

    @Test
    public void testGetDefaultWriteOptions() {
        // Obtain the default WriteOptions instance twice
        WriteOptions first = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptions second = WriteOptionsBuilder.getDefaultWriteOptions();

        // The returned object must never be null
        assertNotNull("Default WriteOptions should not be null", first);

        // The method must return the same singleton instance each time
        assertSame("Subsequent calls should return the same instance", first, second);

        // Verify a few expected default properties (the exact defaults are based on the library's contract)
        // These checks are defensive – they will fail if the defaults change unexpectedly.
        // The WriteOptions class provides getters for its configuration; we test a representative subset.

        // Example: the default should not include class version information
        assertFalse("Default should not write class version", first.isWriteClassVersion());

        // Example: the default should not write the class name
        assertFalse("Default should not write class name", first.isWriteClassName());

        // Example: the default should use the standard accessor factory
        assertNotNull("Default accessor factory must be present", first.getAccessorFactory());

        // Example: the default field filter should be the standard one (no filtering)
        assertNotNull("Default field filter must be present", first.getFieldFilter());

        // Example: the default method filter should be the standard one (no filtering)
        assertNotNull("Default method filter must be present", first.getMethodFilter());
    }
}
