package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_26_STest {

    @Test
    public void testForceMapOutputAsTwoArrays() {
        // Test that enabling the flag results in a WriteOptions with the flag set to true
        WriteOptionsBuilder builderTrue = WriteOptionsBuilder.builder()
                                                             .forceMapOutputAsTwoArrays(true);
        WriteOptions optionsTrue = builderTrue.build();
        assertTrue("forceMapOutputAsTwoArrays should be true when set to true",
                   optionsTrue.isForceMapOutputAsTwoArrays());

        // Test that disabling the flag results in a WriteOptions with the flag set to false
        WriteOptionsBuilder builderFalse = WriteOptionsBuilder.builder()
                                                              .forceMapOutputAsTwoArrays(false);
        WriteOptions optionsFalse = builderFalse.build();
        assertFalse("forceMapOutputAsTwoArrays should be false when set to false",
                    optionsFalse.isForceMapOutputAsTwoArrays());
    }
}
