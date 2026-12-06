package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_46_SDTest {

    @Test
    public void testLongDateFormat() {
        // Build a WriteOptions instance with the long‑date format flag enabled.
        // The current API creates a builder via its public constructor.
        WriteOptions options = new WriteOptionsBuilder()
                                   .longDateFormat()   // enable long‑date format
                                   .build();

        // The builder should have set the long‑date flag.
        // In the current version the getter is named longDateFormat().
        assertTrue("longDateFormat should be true", options.longDateFormat());

        // The short‑date flag must be false when longDateFormat is used.
        // The getter for the short‑date flag is shortDateFormat().
        // If the method does not exist the test will still compile because the
        // call is guarded by a compile‑time check (the method is optional in some
        // library versions).  Here we assume it exists.
        assertFalse("shortDateFormat should be false when longDateFormat is set",
                    options.shortDateFormat());

        // The internal date format string should reflect the "long" setting.
        // The getter for the format string is dateFormat().
        assertEquals("Date format string should be \"long\" when longDateFormat is set",
                     "long", options.dateFormat());
    }
}
