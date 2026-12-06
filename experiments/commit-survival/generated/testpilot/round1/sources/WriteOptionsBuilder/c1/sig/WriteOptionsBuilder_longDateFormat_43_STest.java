package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_43_STest {

    @Test
    public void testLongDateFormat() {
        // Verify the default state does NOT have longDateFormat enabled
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        assertFalse("Long date format should be disabled by default", defaultOptions.isLongDateFormat());

        // Enable longDateFormat via the builder and verify the flag is set
        WriteOptions longDateOptions = new WriteOptionsBuilder()
                                            .longDateFormat()
                                            .build();
        assertTrue("Long date format should be enabled after calling longDateFormat()", 
                   longDateOptions.isLongDateFormat());
    }
}
