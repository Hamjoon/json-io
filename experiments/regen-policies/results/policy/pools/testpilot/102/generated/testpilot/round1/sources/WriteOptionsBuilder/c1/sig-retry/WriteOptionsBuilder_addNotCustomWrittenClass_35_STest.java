package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNotCustomWrittenClass_35_STest {

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add a class that should be treated as "not custom written"
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(Integer.class);

        // Assert: the builder returns itself (fluent API)
        assertSame("addNotCustomWrittenClass should return the same builder instance", builder, returned);

        // Build the options
        WriteOptions options = builder.build();
        assertNotNull("WriteOptions should not be null after build()", options);

        // Use reflection to obtain the internal set of not‑custom‑written classes
        Field field = WriteOptions.class.getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomWritten = (Set<Class<?>>) field.get(options);

        assertNotNull("Internal not‑custom‑written class set should not be null", notCustomWritten);
        assertTrue("The not‑custom‑written class set should contain Integer.class",
                notCustomWritten.contains(Integer.class));
    }
}
