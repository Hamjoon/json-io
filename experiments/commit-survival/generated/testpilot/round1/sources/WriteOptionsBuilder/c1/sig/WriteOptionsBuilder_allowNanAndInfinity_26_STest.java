package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_allowNanAndInfinity_26_STest {

    @Test
    public void testAllowNanAndInfinity() {
        // Default builder – the flag should be false
        WriteOptions defaultOptions = WriteOptionsBuilder.builder()
                                                          .build();
        assertFalse("Default allowNanAndInfinity should be false", defaultOptions.isAllowNanAndInfinity());

        // Explicitly enable the flag
        WriteOptions enabledOptions = WriteOptionsBuilder.builder()
                                                         .allowNanAndInfinity(true)
                                                         .build();
        assertTrue("allowNanAndInfinity(true) should enable the flag", enabledOptions.isAllowNanAndInfinity());

        // Explicitly disable the flag (should be false again)
        WriteOptions disabledOptions = WriteOptionsBuilder.builder()
                                                          .allowNanAndInfinity(false)
                                                          .build();
        assertFalse("allowNanAndInfinity(false) should disable the flag", disabledOptions.isAllowNanAndInfinity());
    }
}
