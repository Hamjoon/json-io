package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_25_SDTest {

    @Test
    public void testForceMapOutputAsTwoArrays() {
        // Test that enabling the flag results in a WriteOptions instance reporting true
        WriteOptions optionsTrue = WriteOptionsBuilder.builder()
                .forceMapOutputAsTwoArrays(true)
                .build();
        assertTrue("forceMapOutputAsTwoArrays(true) should set the flag to true",
                optionsTrue.isForceMapOutputAsTwoArrays());

        // Test that disabling the flag results in a WriteOptions instance reporting false
        WriteOptions optionsFalse = WriteOptionsBuilder.builder()
                .forceMapOutputAsTwoArrays(false)
                .build();
        assertFalse("forceMapOutputAsTwoArrays(false) should set the flag to false",
                optionsFalse.isForceMapOutputAsTwoArrays());
    }
}
