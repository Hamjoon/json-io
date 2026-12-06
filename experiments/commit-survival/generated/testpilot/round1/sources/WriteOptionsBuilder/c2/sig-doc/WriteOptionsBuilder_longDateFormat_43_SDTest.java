package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_43_SDTest {

    @Test
    public void testLongDateFormat() {
        // Verify the default (without calling longDateFormat) is false
        WriteOptions defaultOptions = WriteOptionsBuilder.builder().build();
        assertFalse("By default longDateFormat should be false", defaultOptions.isLongDateFormat());

        // Enable longDateFormat and verify fluent return
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();
        WriteOptionsBuilder returned = builder.longDateFormat();
        assertSame("longDateFormat should return the same builder for chaining", builder, returned);

        // Build the options and verify the flag is now true
        WriteOptions options = builder.build();
        assertTrue("After calling longDateFormat() the flag should be true", options.isLongDateFormat());
    }
}
