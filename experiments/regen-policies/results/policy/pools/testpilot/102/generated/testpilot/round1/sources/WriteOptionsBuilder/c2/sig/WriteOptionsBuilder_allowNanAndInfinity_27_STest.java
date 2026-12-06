package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_allowNanAndInfinity_27_STest {

    @Test
    public void testAllowNanAndInfinity() {
        // Test that enabling the flag results in a WriteOptions instance that reports it as enabled
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.allowNanAndInfinity(true);
        WriteOptions optionsTrue = builderTrue.build();
        assertTrue("allowNanAndInfinity(true) should enable the flag", optionsTrue.isAllowNanAndInfinity());

        // Test that disabling the flag results in a WriteOptions instance that reports it as disabled
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.allowNanAndInfinity(false);
        WriteOptions optionsFalse = builderFalse.build();
        assertFalse("allowNanAndInfinity(false) should disable the flag", optionsFalse.isAllowNanAndInfinity());
    }
}
