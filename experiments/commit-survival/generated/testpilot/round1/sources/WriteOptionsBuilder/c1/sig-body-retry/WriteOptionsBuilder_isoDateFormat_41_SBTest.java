package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateFormat_41_SBTest {

    @Test
    public void testIsoDateFormat() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.isoDateFormat();

        // Use reflection to read the private field that stores the format
        Field dateFormatField = WriteOptionsBuilder.class.getDeclaredField("dateTimeFormat");
        dateFormatField.setAccessible(true);
        Object actualFormat = dateFormatField.get(builder);

        // Assert: the builder should now hold the ISO date format constant
        assertNotNull("The dateTimeFormat field should not be null after isoDateFormat()", actualFormat);
        assertEquals("isoDateFormat() must set the dateTimeFormat to ISO_DATE_FORMAT",
                WriteOptionsBuilder.ISO_DATE_FORMAT,
                actualFormat);
    }
}
