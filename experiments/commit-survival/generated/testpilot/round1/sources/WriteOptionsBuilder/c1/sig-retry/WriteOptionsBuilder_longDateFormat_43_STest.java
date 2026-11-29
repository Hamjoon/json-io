package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_43_STest {

    @Test
    public void testLongDateFormatDefaultAndToggle() {
        // Verify the default state HAS longDateFormat enabled
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        assertTrue("Long date format should be enabled by default", defaultOptions.isLongDateFormat());

        // Explicitly enable longDateFormat via the builder and verify the flag is still true
        WriteOptions enabledOptions = new WriteOptionsBuilder()
                                            .longDateFormat()
                                            .build();
        assertTrue("Long date format should be enabled after calling longDateFormat()", 
                   enabledOptions.isLongDateFormat());

        // Explicitly disable longDateFormat via the builder (using shortDateFormat) and verify the flag is false
        WriteOptions disabledOptions = new WriteOptionsBuilder()
                                            .shortDateFormat()
                                            .build();
        assertFalse("Long date format should be disabled after calling shortDateFormat()", 
                    disabledOptions.isLongDateFormat());
    }
}
