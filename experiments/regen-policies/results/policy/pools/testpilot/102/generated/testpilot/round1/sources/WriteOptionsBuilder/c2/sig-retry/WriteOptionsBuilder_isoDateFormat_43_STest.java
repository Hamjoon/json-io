package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.text.DateFormat;
import java.text.SimpleDateFormat;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateFormat_43_STest {

    @Test
    public void testIsoDateFormat() throws Exception {
        // Arrange – create a fresh builder (use the public constructor; the static builder() method
        // is not present in the version of the library used for the tests)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable ISO‑8601 date formatting
        builder.isoDateFormat();
        WriteOptions options = builder.build();

        // Assert – the date format object is a SimpleDateFormat with the ISO‑8601 pattern used by the library
        DateFormat df = options.getDateFormat();
        assertNotNull("DateFormat should not be null after isoDateFormat()", df);
        assertTrue("DateFormat should be a SimpleDateFormat", df instanceof SimpleDateFormat);
        assertEquals("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                ((SimpleDateFormat) df).toPattern());

        // Assert – the flag that tells the writer to use ISO‑8601 dates is turned on.
        // The WriteOptions class does not expose a public getter for this flag, so we obtain it via reflection.
        Field isoFlagField = WriteOptions.class.getDeclaredField("useIso8601Dates");
        isoFlagField.setAccessible(true);
        boolean isoFlag = (boolean) isoFlagField.get(options);
        assertTrue("ISO‑8601 flag should be true after isoDateFormat()", isoFlag);
    }
}
