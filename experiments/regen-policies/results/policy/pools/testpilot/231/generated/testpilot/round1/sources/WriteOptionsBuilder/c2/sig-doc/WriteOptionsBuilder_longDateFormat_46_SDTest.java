package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_46_SDTest {

    @Test
    public void testLongDateFormat() {
        // Build a WriteOptions instance with the longDateFormat flag enabled
        WriteOptions options = WriteOptionsBuilder.builder()
                                                  .longDateFormat()
                                                  .build();

        // The builder should have set the long‑date flag
        assertTrue("longDateFormat should be true", options.isLongDateFormat());

        // The short‑date flag must be false when longDateFormat is used
        assertFalse("shortDateFormat should be false when longDateFormat is set", options.isShortDateFormat());

        // The internal date format string should reflect the "long" setting
        assertEquals("Date format string should be \"long\" when longDateFormat is set",
                     "long", options.getDateFormat());
    }
}
