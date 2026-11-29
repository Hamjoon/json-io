package com.cedarsoftware.io;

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

        // Use reflection to locate the private map that holds custom writers.
        // The field name may change across versions, so we search for any Map field
        // that contains an entry for Date.class after the format has been set.
        Field writersField = null;
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> customWriters = null;

        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<Class<?>, Object> map = (Map<Class<?>, Object>) f.get(builder);
                if (map != null && map.containsKey(Date.class)) {
                    writersField = f;
                    customWriters = map;
                    break;
                }
            }
        }

        assertNotNull("Could not locate the custom writers map field in WriteOptionsBuilder", writersField);
        assertNotNull("customWriters map should not be null", customWriters);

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
