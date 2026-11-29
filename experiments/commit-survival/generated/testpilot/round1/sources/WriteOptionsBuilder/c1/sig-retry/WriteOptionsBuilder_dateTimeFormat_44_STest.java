package com.cedarsoftware.io;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_dateTimeFormat_44_STest {

    @Test
    public void testDateTimeFormat() throws Exception {
        // Arrange: create a builder and define a custom date‑time format
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .dateTimeFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");

        // Act: build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert: the format stored in the options matches the one supplied.
        // Use reflection to obtain the value because the public getter may not be present
        Field f = WriteOptions.class.getDeclaredField("dateTimeFormat");
        f.setAccessible(true);
        String actual = (String) f.get(options);
        assertEquals("yyyy-MM-dd'T'HH:mm:ss.SSSZ", actual);
    }
}
