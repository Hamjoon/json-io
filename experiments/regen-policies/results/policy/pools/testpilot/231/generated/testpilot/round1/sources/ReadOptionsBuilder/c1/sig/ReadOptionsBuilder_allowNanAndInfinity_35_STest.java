package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_allowNanAndInfinity_35_STest {

    @Test
    public void testAllowNanAndInfinity() {
        // Test that enabling the flag results in a ReadOptions instance that reports it as enabled
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        builderTrue.allowNanAndInfinity(true);
        ReadOptions optsTrue = builderTrue.build();
        assertTrue("allowNanAndInfinity should be true when set to true", optsTrue.isAllowNanAndInfinity());

        // Test that disabling the flag results in a ReadOptions instance that reports it as disabled
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        builderFalse.allowNanAndInfinity(false);
        ReadOptions optsFalse = builderFalse.build();
        assertFalse("allowNanAndInfinity should be false when set to false", optsFalse.isAllowNanAndInfinity());
    }
}
