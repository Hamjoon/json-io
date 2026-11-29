package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code setCustomWrittenClasses} method of {@link WriteOptionsBuilder}.
 * The test verifies that:
 * <ul>
 *   <li>The previously stored custom writers are cleared.</li>
 *   <li>The new map supplied to the method becomes the sole content of the internal {@code customWrittenClasses} map.</li>
 * </ul>
 */
public class WriteOptionsBuilder_setCustomWrittenClasses_30_SBDTest {

    @Test
    public void testSetCustomWrittenClasses() throws Exception {
        // Create the builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // First custom writer map (will be cleared by the second call)
        JsonWriter.JsonClassWriter writer1 = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(String.class, writer1);
        builder.setCustomWrittenClasses(firstMap);

        // Second custom writer map (the one that should remain)
        JsonWriter.JsonClassWriter writer2 = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Integer.class, writer2);
        builder.setCustomWrittenClasses(secondMap);

        // Use reflection to obtain the internal WriteOptions instance
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Use reflection to obtain the internal customWrittenClasses map
        Field customMapField = options.getClass().getDeclaredField("customWrittenClasses");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customMapField.get(options);

        // Verify that only the second map's entry is present
        assertEquals("The customWrittenClasses map should contain exactly one entry after the second call",
                1, internalMap.size());
        assertTrue("The map should contain Integer.class as the key", internalMap.containsKey(Integer.class));
        assertSame("The writer associated with Integer.class should be the second writer",
                writer2, internalMap.get(Integer.class));
        assertFalse("The map should no longer contain the first key (String.class)",
                internalMap.containsKey(String.class));
    }
}
