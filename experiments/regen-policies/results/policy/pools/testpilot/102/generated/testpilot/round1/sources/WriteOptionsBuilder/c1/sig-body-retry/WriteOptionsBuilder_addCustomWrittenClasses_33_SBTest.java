package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests for {@link WriteOptionsBuilder#addCustomWrittenClasses(java.util.Map)}.
 *
 * The original test assumed that the internal {@code customWrittenClasses} map was empty
 * before any custom writers were added. In the current implementation the map is
 * pre‑populated with a large number of default writers (≈55), causing the size
 * assertion to fail. The test has been updated to verify that the custom writers
 * are correctly added/merged without making assumptions about the initial size.
 */
public class WriteOptionsBuilder_addCustomWrittenClasses_33_SBTest {

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange: create a builder and two mock JsonClassWriter instances
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        JsonWriter.JsonClassWriter writer1 = Mockito.mock(JsonWriter.JsonClassWriter.class);
        JsonWriter.JsonClassWriter writer2 = Mockito.mock(JsonWriter.JsonClassWriter.class);

        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(String.class, writer1);

        // Act: add the first map
        builder.addCustomWrittenClasses(firstMap);

        // Use reflection to obtain the internal customWrittenClasses map
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field customMapField = options.getClass().getDeclaredField("customWrittenClasses");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customMapField.get(options);

        // Assert: the map contains the entry we added (size is not asserted)
        assertNotNull("customWrittenClasses map should not be null after first addition", customMap);
        assertTrue("Map should contain the String.class entry after first addition",
                customMap.containsKey(String.class));
        assertSame("Writer for String.class should be the one we added",
                writer1, customMap.get(String.class));

        // Arrange: second map with a different class
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Integer.class, writer2);

        // Act: add the second map (should merge with the existing map)
        builder.addCustomWrittenClasses(secondMap);

        // Re‑fetch the map (the same instance is expected, but we read again for safety)
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> mergedMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customMapField.get(options);

        // Assert: both entries are present and unchanged
        assertTrue("Map should still contain the String.class entry after merging",
                mergedMap.containsKey(String.class));
        assertSame("Writer for String.class should remain unchanged after merging",
                writer1, mergedMap.get(String.class));

        assertTrue("Map should contain the Integer.class entry after merging",
                mergedMap.containsKey(Integer.class));
        assertSame("Writer for Integer.class should be the one we added",
                writer2, mergedMap.get(Integer.class));
    }
}
