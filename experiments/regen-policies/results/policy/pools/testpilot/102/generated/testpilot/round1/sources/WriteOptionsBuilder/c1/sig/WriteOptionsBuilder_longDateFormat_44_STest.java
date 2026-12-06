package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_44_STest {

    @Test
    public void testLongDateFormat() {
        // Build a default options instance – longDateFormat should be false by default
        WriteOptionsBuilder defaultBuilder = WriteOptionsBuilder.builder();
        WriteOptions defaultOptions = defaultBuilder.build();
        assertFalse("longDateFormat should be false by default", defaultOptions.isLongDateFormat());

        // Enable longDateFormat via the builder
        WriteOptionsBuilder longBuilder = WriteOptionsBuilder.builder().longDateFormat();
        WriteOptions longOptions = longBuilder.build();

        // Verify that the flag is now true
        assertTrue("longDateFormat should be true after calling longDateFormat()", longOptions.isLongDateFormat());
    }
}
