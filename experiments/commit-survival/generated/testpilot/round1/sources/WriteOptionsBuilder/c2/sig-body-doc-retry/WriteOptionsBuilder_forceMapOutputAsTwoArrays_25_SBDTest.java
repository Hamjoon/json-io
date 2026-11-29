package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_25_SBDTest {

    @Test
    public void testForceMapOutputAsTwoArrays() {
        // Verify the default value (should be false)
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        assertFalse("Default forceMapOutputAsTwoArrays should be false",
                defaultOptions.isForceMapOutputAsTwoArrays());

        // Explicitly enable the option
        WriteOptions enabledOptions = new WriteOptionsBuilder()
                .forceMapOutputAsTwoArrays(true)
                .build();
        assertTrue("forceMapOutputAsTwoArrays should be true when set to true",
                enabledOptions.isForceMapOutputAsTwoArrays());

        // Explicitly disable the option
        WriteOptions disabledOptions = new WriteOptionsBuilder()
                .forceMapOutputAsTwoArrays(false)
                .build();
        assertFalse("forceMapOutputAsTwoArrays should be false when set to false",
                disabledOptions.isForceMapOutputAsTwoArrays());
    }
}
