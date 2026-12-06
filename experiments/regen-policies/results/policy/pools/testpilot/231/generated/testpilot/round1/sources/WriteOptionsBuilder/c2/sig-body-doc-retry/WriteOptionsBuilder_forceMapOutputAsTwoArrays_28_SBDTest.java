package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_28_SBDTest {

    @Test
    public void testForceMapOutputAsTwoArrays() {
        // Test when the flag is set to true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.forceMapOutputAsTwoArrays(true);
        WriteOptions optionsTrue = builderTrue.build();
        assertTrue("forceMapOutputAsTwoArrays should be true when set to true",
                optionsTrue.isForceMapOutputAsTwoArrays());

        // Test when the flag is set to false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.forceMapOutputAsTwoArrays(false);
        WriteOptions optionsFalse = builderFalse.build();
        assertFalse("forceMapOutputAsTwoArrays should be false when set to false",
                optionsFalse.isForceMapOutputAsTwoArrays());
    }
}
