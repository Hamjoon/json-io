package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_isoDateTimeFormat_42_SBTest {

    @Test
    public void testIsoDateTimeFormat() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.isoDateTimeFormat();

        // Assert: the internal dateTimeFormat field must be set to the ISO constant
        try {
            // Access the private instance field that stores the format
            Field instanceField = WriteOptionsBuilder.class.getDeclaredField("dateTimeFormat");
            instanceField.setAccessible(true);
            Object actual = instanceField.get(builder);

            // Access the private static constant that represents the ISO format
            Field staticField = WriteOptionsBuilder.class.getDeclaredField("ISO_DATE_TIME_FORMAT");
            staticField.setAccessible(true);
            Object expected = staticField.get(null);

            assertEquals("isoDateTimeFormat() should set the dateTimeFormat to the ISO constant",
                         expected, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while verifying isoDateTimeFormat(): " + e);
        }
    }
}
