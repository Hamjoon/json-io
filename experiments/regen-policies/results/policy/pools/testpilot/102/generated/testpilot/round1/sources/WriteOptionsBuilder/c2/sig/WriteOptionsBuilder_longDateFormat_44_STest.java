package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_44_STest {

    @Test
    public void testLongDateFormat() {
        // Obtain a fresh builder
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // Verify that the fluent API returns the same builder instance
        WriteOptionsBuilder returned = builder.longDateFormat();
        assertSame("longDateFormat() should return the same builder instance", builder, returned);

        // Build the WriteOptions and verify the longDateFormat flag is set
        WriteOptions options = builder.build();
        assertTrue("WriteOptions should have longDateFormat enabled", options.isLongDateFormat());

        // The shortDateFormat flag must be disabled when longDateFormat is enabled
        assertFalse("WriteOptions should not have shortDateFormat enabled when longDateFormat is set",
                options.isShortDateFormat());
    }
}
