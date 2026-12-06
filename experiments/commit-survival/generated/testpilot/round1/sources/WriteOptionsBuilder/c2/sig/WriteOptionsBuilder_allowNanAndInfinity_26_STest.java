package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_allowNanAndInfinity_26_STest {

    @Test
    public void testAllowNanAndInfinity() {
        // Create a fresh builder – the default should NOT allow NaN/Infinity
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions defaultOptions = builder.build();
        assertFalse("Default should not allow NaN/Infinity", defaultOptions.isAllowNanAndInfinity());

        // Enable the flag and verify the builder returns itself (fluent API)
        WriteOptionsBuilder returned = builder.allowNanAndInfinity(true);
        assertSame("allowNanAndInfinity should return the same builder instance", builder, returned);

        // Build options and verify the flag is now true
        WriteOptions enabledOptions = builder.build();
        assertTrue("Flag should be true after allowNanAndInfinity(true)", enabledOptions.isAllowNanAndInfinity());

        // Disable the flag again and verify the change is reflected
        builder.allowNanAndInfinity(false);
        WriteOptions disabledOptions = builder.build();
        assertFalse("Flag should be false after allowNanAndInfinity(false)", disabledOptions.isAllowNanAndInfinity());
    }
}
