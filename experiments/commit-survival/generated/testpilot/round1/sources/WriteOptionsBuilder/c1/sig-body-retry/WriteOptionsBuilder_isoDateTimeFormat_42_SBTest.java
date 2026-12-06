package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Verifies that {@link WriteOptionsBuilder#isoDateTimeFormat()} correctly sets the
 * date‑time format on the underlying {@link WriteOptions} instance to the ISO constant.
 */
public class WriteOptionsBuilder_isoDateTimeFormat_42_SBTest {

    @Test
    public void testIsoDateTimeFormat() {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – invoke the method under test
        builder.isoDateTimeFormat();

        try {
            /* -----------------------------------------------------------------
             * The builder does not store the format directly; it delegates to an
             * internal WriteOptions instance (field name: "options").
             * ----------------------------------------------------------------- */
            Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object writeOptions = optionsField.get(builder);

            // The WriteOptions class holds the actual format in a field called
            // "dateTimeFormat".  Retrieve it via reflection.
            Field formatField = writeOptions.getClass().getDeclaredField("dateTimeFormat");
            formatField.setAccessible(true);
            Object actual = formatField.get(writeOptions);

            // The ISO constant lives in WriteOptionsBuilder as a private static field.
            Field isoField = WriteOptionsBuilder.class.getDeclaredField("ISO_DATE_TIME_FORMAT");
            isoField.setAccessible(true);
            Object expected = isoField.get(null);

            assertEquals(
                "isoDateTimeFormat() should set the dateTimeFormat to the ISO constant",
                expected,
                actual
            );
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while verifying isoDateTimeFormat(): " + e);
        }
    }
}
