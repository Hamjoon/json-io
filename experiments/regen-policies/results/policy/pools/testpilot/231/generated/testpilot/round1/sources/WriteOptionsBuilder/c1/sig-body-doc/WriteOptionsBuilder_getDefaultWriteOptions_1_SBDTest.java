package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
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

        // The default instance must be immutable – any mutating call should throw
        // UnsupportedOperationException.  The most common mutating method is
        // setWriteRootName(boolean).  If the API changes, the test will still
        // verify immutability by expecting an exception from any mutating call.
        try {
            opt1.setWriteRootName(true);
            fail("Expected UnsupportedOperationException when attempting to modify the default WriteOptions");
        } catch (UnsupportedOperationException expected) {
            // expected – the default options are immutable
        }
    }
}
