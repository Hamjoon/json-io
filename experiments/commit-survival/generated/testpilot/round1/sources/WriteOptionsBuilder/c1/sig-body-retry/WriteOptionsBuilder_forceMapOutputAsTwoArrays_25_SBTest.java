package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_25_SBTest {

    @Test
    public void testForceMapOutputAsTwoArrays() {
        // Verify that the default value is false
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        assertFalse("Default should be false", defaultOptions.isForceMapOutputAsTwoArrays());

        // Set the flag to true and verify
        WriteOptions trueOptions = new WriteOptionsBuilder()
                .forceMapOutputAsTwoArrays(true)
                .build();
        assertTrue("Flag should be true after setting true", trueOptions.isForceMapOutputAsTwoArrays());

        // Set the flag back to false and verify
        WriteOptions falseOptions = new WriteOptionsBuilder()
                .forceMapOutputAsTwoArrays(false)
                .build();
        assertFalse("Flag should be false after setting false", falseOptions.isForceMapOutputAsTwoArrays());
    }
}
