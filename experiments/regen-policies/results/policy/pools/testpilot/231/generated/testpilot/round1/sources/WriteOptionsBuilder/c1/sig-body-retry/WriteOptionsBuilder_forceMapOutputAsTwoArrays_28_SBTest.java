package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_28_SBTest {

    @Test
    public void testForceMapOutputAsTwoArrays() {
        // When the flag is set to true the resulting WriteOptions must reflect that
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.forceMapOutputAsTwoArrays(true).build();
        assertTrue("forceMapOutputAsTwoArrays should be true when set to true",
                optionsTrue.isForceMapOutputAsTwoArrays());

        // When the flag is set to false the resulting WriteOptions must reflect that
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.forceMapOutputAsTwoArrays(false).build();
        assertFalse("forceMapOutputAsTwoArrays should be false when set to false",
                optionsFalse.isForceMapOutputAsTwoArrays());
    }
}
