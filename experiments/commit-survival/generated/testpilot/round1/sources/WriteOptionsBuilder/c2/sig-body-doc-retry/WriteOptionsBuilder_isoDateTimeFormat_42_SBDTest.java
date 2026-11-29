package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateTimeFormat_42_SBDTest {

    @Test
    public void testIsoDateTimeFormat() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        WriteOptionsBuilder returned = builder.isoDateTimeFormat();

        // Assert 1: the method returns the same builder instance (fluent API)
        assertSame("isoDateTimeFormat should return the same builder for chaining", builder, returned);

        // -----------------------------------------------------------------
        // The date‑time format is stored inside the WriteOptions instance that
        // the builder holds.  First obtain that internal WriteOptions object.
        // -----------------------------------------------------------------
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);
        assertNotNull("WriteOptions instance should not be null", writeOptions);

        // -----------------------------------------------------------------
        // Now read the private 'dateTimeFormat' field from the WriteOptions
        // object.
        // -----------------------------------------------------------------
        Field dateTimeFormatField = writeOptions.getClass().getDeclaredField("dateTimeFormat");
        dateTimeFormatField.setAccessible(true);
        String actualFormat = (String) dateTimeFormatField.get(writeOptions);

        // -----------------------------------------------------------------
        // Retrieve the expected ISO constant.  It may be defined either in
        // WriteOptionsBuilder or in WriteOptions, so we try both.
        // -----------------------------------------------------------------
        String expectedFormat;
        try {
            Field isoConst = WriteOptionsBuilder.class.getDeclaredField("ISO_DATE_TIME_FORMAT");
            isoConst.setAccessible(true);
            expectedFormat = (String) isoConst.get(null);
        } catch (NoSuchFieldException e) {
            // fallback to WriteOptions
            Field isoConst = writeOptions.getClass().getDeclaredField("ISO_DATE_TIME_FORMAT");
            isoConst.setAccessible(true);
            expectedFormat = (String) isoConst.get(null);
        }

        // -----------------------------------------------------------------
        // Verify that the builder correctly set the format to the ISO constant.
        // -----------------------------------------------------------------
        assertEquals("isoDateTimeFormat should set dateTimeFormat to the ISO constant",
                     expectedFormat, actualFormat);
    }
}
