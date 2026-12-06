package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomWrittenClass_32_STest {

    @Test
    public void testAddCustomWrittenClass() throws Exception {
        // Arrange: create a builder and a dummy class + writer
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        class Dummy {}

        // JsonClassWriter is not a functional interface, so we must use an anonymous class.
        JsonWriter.JsonClassWriter dummyWriter = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(JsonWriter jsonWriter, Object obj, OutputStream output) throws IOException {
                // no‑op writer for testing
            }
        };

        // Act: add the custom writer for Dummy.class
        builder.addCustomWrittenClass(Dummy.class, dummyWriter);

        // Assert: the internal map that stores custom writers contains the entry
        // The field name in WriteOptionsBuilder is "customWriters" (as used by the library).
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("customWriters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) mapField.get(builder);

        assertNotNull("Custom writers map should not be null", customMap);
        assertEquals("Custom writers map should contain exactly one entry", 1, customMap.size());
        assertTrue("Custom writers map should contain the Dummy class as a key",
                customMap.containsKey(Dummy.class));
        assertSame("The stored writer should be the same instance that was added",
                dummyWriter, customMap.get(Dummy.class));
    }
}
