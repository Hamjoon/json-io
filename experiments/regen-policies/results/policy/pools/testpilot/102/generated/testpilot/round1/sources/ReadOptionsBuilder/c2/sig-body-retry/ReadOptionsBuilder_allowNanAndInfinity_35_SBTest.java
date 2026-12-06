package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_allowNanAndInfinity_35_SBTest {

    @Test
    public void testAllowNanAndInfinity() {
        // Verify the default value (should be false)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("Default allowNanAndInfinity should be false", defaultOptions.isAllowNanAndInfinity());

        // Enable the option and verify it is set to true
        ReadOptions enabledOptions = new ReadOptionsBuilder()
                .allowNanAndInfinity(true)
                .build();
        assertTrue("allowNanAndInfinity should be true when enabled", enabledOptions.isAllowNanAndInfinity());

        // Explicitly disable the option and verify it is set to false
        ReadOptions disabledOptions = new ReadOptionsBuilder()
                .allowNanAndInfinity(false)
                .build();
        assertFalse("allowNanAndInfinity should be false when disabled", disabledOptions.isAllowNanAndInfinity());
    }
}
