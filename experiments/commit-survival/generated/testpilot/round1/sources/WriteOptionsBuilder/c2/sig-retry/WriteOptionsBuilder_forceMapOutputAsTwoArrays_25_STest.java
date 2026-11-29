package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_25_STest {

    @Test
    public void testForceMapOutputAsTwoArrays() {
        // 1. Verify the default value (should be false)
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        assertFalse("Default forceMapOutputAsTwoArrays should be false",
                defaultOptions.isForceMapOutputAsTwoArrays());

        // 2. Enable the flag and verify it is set to true
        WriteOptions enabledOptions = new WriteOptionsBuilder()
                .forceMapOutputAsTwoArrays(true)
                .build();
        assertTrue("forceMapOutputAsTwoArrays should be true after enabling",
                enabledOptions.isForceMapOutputAsTwoArrays());

        // 3. Disable the flag explicitly and verify it is false again
        WriteOptions disabledOptions = new WriteOptionsBuilder()
                .forceMapOutputAsTwoArrays(false)
                .build();
        assertFalse("forceMapOutputAsTwoArrays should be false after disabling",
                disabledOptions.isForceMapOutputAsTwoArrays());
    }
}
