package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_dateTimeFormat_44_SDTest {

    @Test
    public void testDateTimeFormat() throws Exception {
        // Arrange – create a fresh builder instance
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // Act – set a custom date‑time format
        String expectedFormat = "yyyy-MM-dd HH:mm:ss.SSS";
        builder.dateTimeFormat(expectedFormat);

        // Assert – the private field that stores the format must contain the value we set.
        // The field name used by WriteOptionsBuilder is "dateTimeFormat".
        Field formatField = WriteOptionsBuilder.class.getDeclaredField("dateTimeFormat");
        formatField.setAccessible(true);
        Object actual = formatField.get(builder);

        assertNotNull("The dateTimeFormat field should not be null after setting a format", actual);
        assertEquals("The dateTimeFormat field should contain the format supplied to dateTimeFormat()", 
                     expectedFormat, actual);
    }
}
