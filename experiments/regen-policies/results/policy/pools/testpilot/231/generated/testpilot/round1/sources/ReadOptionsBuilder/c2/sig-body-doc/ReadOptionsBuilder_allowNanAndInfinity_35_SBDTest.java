package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_allowNanAndInfinity_35_SBDTest {

    @Test
    public void testAllowNanAndInfinity() {
        // Verify that the default value is false (the library defaults to disallowing NaN/Infinity)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("Default allowNanAndInfinity should be false", defaultOptions.isAllowNanAndInfinity());

        // Enable the flag and verify that the built options reflect the change
        ReadOptions enabledOptions = new ReadOptionsBuilder()
                .allowNanAndInfinity(true)
                .build();
        assertTrue("allowNanAndInfinity(true) should enable the flag", enabledOptions.isAllowNanAndInfinity());

        // Disable the flag explicitly and verify that the built options reflect the change
        ReadOptions disabledOptions = new ReadOptionsBuilder()
                .allowNanAndInfinity(false)
                .build();
        assertFalse("allowNanAndInfinity(false) should disable the flag", disabledOptions.isAllowNanAndInfinity());
    }
}
