package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_25_SBDTest {

    @Test
    public void testForceMapOutputAsTwoArrays() {
        // default builder – the flag should be false
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        assertFalse("Default forceMapOutputAsTwoArrays should be false",
                defaultOptions.isForceMapOutputAsTwoArrays());

        // explicitly set to true
        WriteOptions trueOptions = new WriteOptionsBuilder()
                .forceMapOutputAsTwoArrays(true)
                .build();
        assertTrue("forceMapOutputAsTwoArrays(true) should set the flag to true",
                trueOptions.isForceMapOutputAsTwoArrays());

        // explicitly set back to false
        WriteOptions falseOptions = new WriteOptionsBuilder()
                .forceMapOutputAsTwoArrays(false)
                .build();
        assertFalse("forceMapOutputAsTwoArrays(false) should set the flag to false",
                falseOptions.isForceMapOutputAsTwoArrays());
    }
}
