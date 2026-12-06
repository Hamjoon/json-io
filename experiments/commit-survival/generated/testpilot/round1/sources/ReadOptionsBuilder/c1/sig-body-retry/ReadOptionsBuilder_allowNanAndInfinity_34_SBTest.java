package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_allowNanAndInfinity_34_SBTest {

    @Test
    public void testAllowNanAndInfinity() {
        // Create a fresh builder – the default should be false
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions defaultOptions = builder.build();
        assertFalse("Default allowNanAndInfinity should be false", defaultOptions.isAllowNanAndInfinity());

        // Enable the flag and verify the built options reflect the change
        ReadOptions enabledOptions = builder.allowNanAndInfinity(true).build();
        assertTrue("allowNanAndInfinity should be true after enabling", enabledOptions.isAllowNanAndInfinity());

        // Disable the flag again and verify
        ReadOptions disabledOptions = builder.allowNanAndInfinity(false).build();
        assertFalse("allowNanAndInfinity should be false after disabling", disabledOptions.isAllowNanAndInfinity());
    }
}
