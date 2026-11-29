package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_getDefaultWriteOptions_1_SBDTest {

    @Test
    public void testGetDefaultWriteOptions() {
        // Obtain the default WriteOptions twice
        WriteOptionsBuilder.WriteOptions opt1 = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptionsBuilder.WriteOptions opt2 = WriteOptionsBuilder.getDefaultWriteOptions();

        // The default options should never be null
        assertNotNull("Default WriteOptions should not be null", opt1);

        // The same instance should be returned each time (unmodifiable singleton)
        assertSame("Subsequent calls should return the same WriteOptions instance", opt1, opt2);
    }
}
