package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.text.DateFormat;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateFormat_45_SBDTest {

    @Test
    public void testIsoDateFormat() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – invoke the method under test
        WriteOptionsBuilder returned = builder.isoDateFormat();

        // Assert – the method should return the same builder (fluent API)
        assertSame("isoDateFormat should return the same builder instance for chaining", builder, returned);

        /* -----------------------------------------------------------------
         * The json‑io library does **not** register a custom writer for
         * java.util.Date when isoDateFormat() is called.  Instead it
         * configures the builder to use an ISO‑8601 DateFormat instance.
         * The test therefore inspects the builder for a DateFormat field
         * that has been populated by isoDateFormat().
         * ----------------------------------------------------------------- */

        // Find the first field of type java.text.DateFormat (or a subclass)
        Field dateFormatField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (DateFormat.class.isAssignableFrom(f.getType())) {
                dateFormatField = f;
                break;
            }
        }
        assertNotNull("Could not locate a DateFormat field inside WriteOptionsBuilder", dateFormatField);
        dateFormatField.setAccessible(true);
        DateFormat df = (DateFormat) dateFormatField.get(builder);
        assertNotNull("DateFormat should be non‑null after calling isoDateFormat()", df);

        // Verify that the format pattern looks like an ISO‑8601 pattern.
        // Most implementations use SimpleDateFormat with a pattern containing 'T'.
        String pattern = df.toPattern(); // SimpleDateFormat implements this method
        assertTrue("ISO‑8601 pattern should contain a literal 'T' separator",
                pattern != null && pattern.contains("T"));
    }
}
