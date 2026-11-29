package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@code longDateFormat()} method of {@link WriteOptionsBuilder}.
 * The method should configure the builder to use the string value {@code "long"}
 * for the internal date‑format setting.
 */
public class WriteOptionsBuilder_longDateFormat_43_STest {

    @Test
    public void testLongDateFormat() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – invoke the method under test
        builder.longDateFormat();

        // Assert – the private field that stores the date format must now be "long"
        Field dateFormatField = WriteOptionsBuilder.class.getDeclaredField("dateFormat");
        dateFormatField.setAccessible(true);
        Object value = dateFormatField.get(builder);

        assertEquals("The longDateFormat() method should set the date format to \"long\"",
                     "long", value);
    }
}
