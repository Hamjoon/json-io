package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_isoDateFormat_43_STest {

    @Test
    public void testIsoDateFormat() throws Exception {
        // Build a WriteOptions instance with isoDateFormat enabled.
        // Use the public constructor of WriteOptionsBuilder (the static builder() method
        // is not present in the version of the library used for the test).
        WriteOptions options = new WriteOptionsBuilder()
                .isoDateFormat()
                .build();

        // The WriteOptions class stores the date format in a private field named "dateFormat".
        // Use reflection to verify that the field has been set to a non‑null ISO‑8601 pattern.
        Field dateFormatField = WriteOptions.class.getDeclaredField("dateFormat");
        dateFormatField.setAccessible(true);
        Object value = dateFormatField.get(options);

        assertNotNull("dateFormat should be set when isoDateFormat() is called", value);
        assertTrue("dateFormat should be a String", value instanceof String);

        String fmt = (String) value;
        // A typical ISO‑8601 format contains a 'T' separator and a timezone designator.
        assertTrue("ISO date format should contain a 'T' separator", fmt.contains("T"));
        assertTrue("ISO date format should contain a timezone designator", fmt.contains("Z") || fmt.contains("XXX"));
    }
}
