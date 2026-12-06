package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_28_STest {

    @Test
    public void testForceMapOutputAsTwoArrays() {
        // Test that enabling the flag results in a WriteOptions instance with the flag set to true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.forceMapOutputAsTwoArrays(true).build();
        assertNotNull("WriteOptions should not be null when built", optionsTrue);
        assertTrue("forceMapOutputAsTwoArrays(true) should set the flag to true",
                optionsTrue.isForceMapOutputAsTwoArrays());

        // Test that disabling the flag results in a WriteOptions instance with the flag set to false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.forceMapOutputAsTwoArrays(false).build();
        assertNotNull("WriteOptions should not be null when built", optionsFalse);
        assertFalse("forceMapOutputAsTwoArrays(false) should set the flag to false",
                optionsFalse.isForceMapOutputAsTwoArrays());
    }
}
