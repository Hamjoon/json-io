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

        // -----------------------------------------------------------------
        // The actual pattern is stored inside the WriteOptions instance that
        // the builder holds.  The builder has a private field named "options"
        // (type WriteOptions).  Inside WriteOptions the field that holds the
        // pattern is called "dateTimeFormat".  We use reflection to reach both
        // fields and verify the value.
        // -----------------------------------------------------------------
        // 1. Get the WriteOptions instance from the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);
        assertNotNull("WriteOptions instance inside the builder should not be null", writeOptions);

        // 2. Get the dateTimeFormat field from the WriteOptions instance
        Field fmtField = writeOptions.getClass().getDeclaredField("dateTimeFormat");
        fmtField.setAccessible(true);
        Object actual = fmtField.get(writeOptions);

        // 3. Verify the stored pattern
        assertNotNull("Internal dateTimeFormat field should not be null after setting", actual);
        assertEquals("The stored date‑time format does not match the supplied pattern",
                     pattern, actual);
    }
}
