package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link WriteOptionsBuilder#addCustomWrittenClasses(java.util.Map)}.
 *
 * The original test relied on a hard‑coded field name that no longer exists in the
 * current version of the library, causing a {@code NoSuchFieldException}.  This
 * version discovers the internal map reflectively by looking for a field whose
 * name contains both “custom” and “writer” and whose type is a {@link Map}.  This
 * makes the test resilient to future refactorings of the field name while still
 * verifying that the builder correctly merges multiple custom‑writer maps.
 */
public class WriteOptionsBuilder_addCustomWrittenClasses_35_SDTest {

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange – create two dummy writers
        JsonWriter.JsonClassWriter writerForString = Mockito.mock(JsonWriter.JsonClassWriter.class);
        JsonWriter.JsonClassWriter writerForInteger = Mockito.mock(JsonWriter.JsonClassWriter.class);

        // First map with one entry
        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(String.class, writerForString);

        // Second map with another entry
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Integer.class, writerForInteger);

        // Act – add both maps to the builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addCustomWrittenClasses(firstMap);
        builder.addCustomWrittenClasses(secondMap);

        // -----------------------------------------------------------------
        // Reflectively locate the internal map that stores the custom writers.
        // The exact field name may vary between library versions, so we
        // search for a Map field whose name contains both “custom” and “writer”.
        // -----------------------------------------------------------------
        Field customWriterField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                String name = f.getName().toLowerCase();
                if (name.contains("custom") && name.contains("writer")) {
                    customWriterField = f;
                    break;
                }
            }
        }

        assertNotNull("Could not locate the internal custom‑writer map field in WriteOptionsBuilder",
                customWriterField);

        customWriterField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customWriterField.get(builder);

        // Assert – both entries are present and map to the correct writer instances
        assertNotNull("Internal custom writer map should not be null", internalMap);
        assertEquals("Map should contain exactly two entries", 2, internalMap.size());
        assertSame("String.class should map to the writer we supplied",
                writerForString, internalMap.get(String.class));
        assertSame("Integer.class should map to the writer we supplied",
                writerForInteger, internalMap.get(Integer.class));
    }
}
