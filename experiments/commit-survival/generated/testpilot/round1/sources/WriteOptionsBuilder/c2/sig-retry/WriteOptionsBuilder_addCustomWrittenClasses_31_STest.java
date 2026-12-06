package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addCustomWrittenClasses(java.util.Map)}.
 *
 * The original test failed because the field {@code customWrittenClasses} does not exist on
 * {@link WriteOptionsBuilder}. The map is actually stored inside the {@link WriteOptions}
 * instance that the builder creates. This test now builds the {@link WriteOptions} and
 * uses reflection to locate the internal map (fall‑back to the first {@link Map} field if the
 * exact name changes in future library versions).
 */
public class WriteOptionsBuilder_addCustomWrittenClasses_31_STest {

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange: create a builder and a mock JsonClassWriter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);

        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        customMap.put(Integer.class, mockWriter);

        // Act: add the custom map to the builder and build the options
        builder.addCustomWrittenClasses(customMap);
        WriteOptions options = builder.build();

        // Locate the internal map that holds the custom writers.
        // The field is private; we first try the documented name, otherwise we pick the first Map field.
        Field mapField;
        try {
            mapField = WriteOptions.class.getDeclaredField("customWrittenClasses");
        } catch (NoSuchFieldException e) {
            // Defensive fallback – find any Map field in WriteOptions
            mapField = null;
            for (Field f : WriteOptions.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    mapField = f;
                    break;
                }
            }
            if (mapField == null) {
                fail("Unable to locate the internal customWrittenClasses map in WriteOptions");
                return; // never reached
            }
        }
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) mapField.get(options);

        // Assert: the internal map now contains the entry we added.
        assertNotNull("Internal customWrittenClasses map should not be null", internalMap);
        assertTrue("Internal map should contain the Integer key", internalMap.containsKey(Integer.class));
        assertSame("The writer stored in the internal map should be the mock we supplied",
                mockWriter, internalMap.get(Integer.class));
    }
}
