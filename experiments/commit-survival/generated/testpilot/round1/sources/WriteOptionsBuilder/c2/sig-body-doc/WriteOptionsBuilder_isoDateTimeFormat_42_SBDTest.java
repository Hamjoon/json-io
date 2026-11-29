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

        // Assert 2: the internal dateTimeFormat field is set to the ISO constant
        // Access the private instance field 'dateTimeFormat'
        Field dateTimeFormatField = WriteOptionsBuilder.class.getDeclaredField("dateTimeFormat");
        dateTimeFormatField.setAccessible(true);
        String actualFormat = (String) dateTimeFormatField.get(builder);

        // Access the private static constant 'ISO_DATE_TIME_FORMAT'
        Field isoConstantField = WriteOptionsBuilder.class.getDeclaredField("ISO_DATE_TIME_FORMAT");
        isoConstantField.setAccessible(true);
        String expectedFormat = (String) isoConstantField.get(null);

        assertEquals("isoDateTimeFormat should set dateTimeFormat to the ISO constant",
                     expectedFormat, actualFormat);
    }
}
