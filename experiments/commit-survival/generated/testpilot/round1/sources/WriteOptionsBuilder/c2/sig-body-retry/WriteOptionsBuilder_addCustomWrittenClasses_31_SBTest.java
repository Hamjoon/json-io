package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addCustomWrittenClasses(java.util.Map)}.
 */
public class WriteOptionsBuilder_addCustomWrittenClasses_31_SBTest {

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange: create a builder and a mock JsonClassWriter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);

        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        customMap.put(String.class, mockWriter);

        // Act: add the custom map to the builder
        builder.addCustomWrittenClasses(customMap);

        // Use reflection to obtain the internal options.customWrittenClasses map
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field customWrittenClassesField = options.getClass().getDeclaredField("customWrittenClasses");
        customWrittenClassesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customWrittenClassesField.get(options);

        // Assert: the internal map contains the entry we added
        assertNotNull("Internal customWrittenClasses map should not be null", internalMap);
        assertTrue("Map should contain the String.class key", internalMap.containsKey(String.class));
        assertSame("Map should contain the exact writer instance we supplied",
                mockWriter, internalMap.get(String.class));

        // Also verify that adding another map merges correctly (putAll semantics)
        JsonWriter.JsonClassWriter anotherMock = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Integer.class, anotherMock);
        builder.addCustomWrittenClasses(secondMap);

        // Re‑fetch the internal map (it is the same instance, but we read again for clarity)
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> mergedMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customWrittenClassesField.get(options);

        // Verify that both entries are present and map to the correct writer instances.
        assertTrue("Merged map should still contain the String.class key", mergedMap.containsKey(String.class));
        assertSame("String.class should still map to the original mock writer",
                mockWriter, mergedMap.get(String.class));

        assertTrue("Merged map should contain the Integer.class key", mergedMap.containsKey(Integer.class));
        assertSame("Integer.class should map to the second mock writer",
                anotherMock, mergedMap.get(Integer.class));

        // Ensure that the map grew (it may already contain default entries, so we only check that it
        // is at least as large as before plus one new entry).
        assertTrue("Merged map should have at least one more entry than before adding the second map",
                mergedMap.size() >= internalMap.size() + 1);
    }
}
