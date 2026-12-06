package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_allowNanAndInfinity_35_SBDTest {

    @Test
    public void testAllowNanAndInfinity() {
        // Test that enabling the flag results in a ReadOptions instance with the flag set to true
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        ReadOptions optionsTrue = builderTrue.allowNanAndInfinity(true).build();
        assertTrue("allowNanAndInfinity should be true when set to true", optionsTrue.isAllowNanAndInfinity());

        // Test that disabling the flag results in a ReadOptions instance with the flag set to false
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        ReadOptions optionsFalse = builderFalse.allowNanAndInfinity(false).build();
        assertFalse("allowNanAndInfinity should be false when set to false", optionsFalse.isAllowNanAndInfinity());
    }
}
