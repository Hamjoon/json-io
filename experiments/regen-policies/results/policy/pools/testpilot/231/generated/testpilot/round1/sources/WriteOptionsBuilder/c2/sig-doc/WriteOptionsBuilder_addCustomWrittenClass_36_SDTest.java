package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addCustomWrittenClass(Class, JsonWriter.JsonClassWriter)}.
 */
public class WriteOptionsBuilder_addCustomWrittenClass_36_SDTest {

    // a simple class used as a key for the custom writer map
    private static class DummyClass {}

    @Test
    public void testAddCustomWrittenClass() throws Exception {
        // Arrange: create a builder and a mock writer
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);

        // Act: add the custom writer for DummyClass
        builder.addCustomWrittenClass(DummyClass.class, mockWriter);

        // Assert: the internal map (named "customWriters") now contains the entry
        Field field = WriteOptionsBuilder.class.getDeclaredField("customWriters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> map = (Map<Class<?>, JsonWriter.JsonClassWriter>) field.get(builder);

        assertNotNull("customWriters map should not be null", map);
        assertEquals("customWriters map should contain exactly one entry", 1, map.size());
        assertTrue("customWriters map should contain the DummyClass key", map.containsKey(DummyClass.class));
        assertSame("customWriters map should contain the exact writer instance supplied",
                mockWriter, map.get(DummyClass.class));
    }
}
