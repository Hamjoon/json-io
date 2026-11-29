package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.Writers;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_dateTimeFormat_44_SBDTest {

    @Test
    public void testDateTimeFormat() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – set a custom date‑time format
        String fmt = "yyyy/MM/dd HH:mm:ss";
        builder.dateTimeFormat(fmt);

        // Use reflection to obtain the private map that holds custom writers
        Field writersField = WriteOptionsBuilder.class.getDeclaredField("customWriters");
        writersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> customWriters = (Map<Class<?>, Object>) writersField.get(builder);

        // Assert – the map must contain an entry for java.util.Date
        assertTrue("customWriters should contain Date.class", customWriters.containsKey(Date.class));

        // Retrieve the writer that was stored for Date.class
        Object writer = customWriters.get(Date.class);
        assertNotNull("Writer for Date.class must not be null", writer);
        assertTrue("Writer should be an instance of Writers.DateWriter",
                writer instanceof Writers.DateWriter);

        // Verify that the writer holds the format we supplied
        Field formatField = writer.getClass().getDeclaredField("format");
        formatField.setAccessible(true);
        String actualFormat = (String) formatField.get(writer);
        assertEquals("The format stored in DateWriter must match the supplied format", fmt, actualFormat);
    }
}
