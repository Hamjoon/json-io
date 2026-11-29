package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_26_STest {

    @Test
    public void testForceMapOutputAsTwoArrays() {
        // Test that enabling the flag results in a WriteOptions with the flag set to true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder()
                                             .forceMapOutputAsTwoArrays(true);
        WriteOptions optionsTrue = builderTrue.build();
        assertTrue("forceMapOutputAsTwoArrays should be true when set to true",
                   optionsTrue.isForceMapOutputAsTwoArrays());

        // Test that disabling the flag results in a WriteOptions with the flag set to false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder()
                                              .forceMapOutputAsTwoArrays(false);
        WriteOptions optionsFalse = builderFalse.build();
        assertFalse("forceMapOutputAsTwoArrays should be false when set to false",
                    optionsFalse.isForceMapOutputAsTwoArrays());
    }
}
