package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_dateTimeFormat_44_SDTest {

    @Test
    public void testDateTimeFormat() throws Exception {
        // Arrange – create a builder and define a custom date‑time pattern
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String pattern = "yyyy/MM/dd HH-mm-ss";

        // Act – set the pattern via the method under test
        WriteOptionsBuilder returned = builder.dateTimeFormat(pattern);

        // Assert – the builder should return itself for chaining
        assertSame("dateTimeFormat should return the same builder instance", builder, returned);

        // Assert – the internal field that stores the pattern must contain the supplied value.
        // The field name in WriteOptionsBuilder is "dateTimeFormat".  Use reflection to read it.
        Field f = WriteOptionsBuilder.class.getDeclaredField("dateTimeFormat");
        f.setAccessible(true);
        Object actual = f.get(builder);
        assertNotNull("Internal dateTimeFormat field should not be null after setting", actual);
        assertEquals("The stored date‑time format does not match the supplied pattern", pattern, actual);
    }
}
