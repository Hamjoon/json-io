package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_getDefaultWriteOptions_1_SBTest {

    @Test
    public void testGetDefaultWriteOptions() {
        // Obtain the default WriteOptions instance twice
        WriteOptions first = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptions second = WriteOptionsBuilder.getDefaultWriteOptions();

        // The default instance must never be null
        assertNotNull("Default WriteOptions should not be null", first);

        // The method should return the same singleton instance on each call
        assertSame("Default WriteOptions should be a singleton (same instance)", first, second);
    }
}
