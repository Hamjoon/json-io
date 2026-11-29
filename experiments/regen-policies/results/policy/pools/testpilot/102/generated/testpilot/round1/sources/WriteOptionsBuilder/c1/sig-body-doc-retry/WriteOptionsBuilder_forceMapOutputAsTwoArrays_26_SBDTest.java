package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_26_SBDTest {

    @Test
    public void testForceMapOutputAsTwoArrays() {
        // Verify that setting the flag to true results in a WriteOptions with the flag true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.forceMapOutputAsTwoArrays(true);
        WriteOptions optionsTrue = builderTrue.build();
        assertTrue("forceMapOutputAsTwoArrays should be true when set to true",
                optionsTrue.isForceMapOutputAsTwoArrays());

        // Verify that setting the flag to false results in a WriteOptions with the flag false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.forceMapOutputAsTwoArrays(false);
        WriteOptions optionsFalse = builderFalse.build();
        assertFalse("forceMapOutputAsTwoArrays should be false when set to false",
                optionsFalse.isForceMapOutputAsTwoArrays());
    }
}
