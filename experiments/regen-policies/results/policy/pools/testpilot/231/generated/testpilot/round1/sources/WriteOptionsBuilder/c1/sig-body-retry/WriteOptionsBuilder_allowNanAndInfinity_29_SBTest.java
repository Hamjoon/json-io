package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_allowNanAndInfinity_29_SBTest {

    @Test
    public void testAllowNanAndInfinity() {
        // Test that enabling the flag results in a WriteOptions with the flag set to true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.allowNanAndInfinity(true);
        WriteOptions optionsTrue = builderTrue.build();
        assertTrue("allowNanAndInfinity should be true when set to true",
                optionsTrue.isAllowNanAndInfinity());

        // Test that disabling the flag results in a WriteOptions with the flag set to false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.allowNanAndInfinity(false);
        WriteOptions optionsFalse = builderFalse.build();
        assertFalse("allowNanAndInfinity should be false when set to false",
                optionsFalse.isAllowNanAndInfinity());
    }
}
