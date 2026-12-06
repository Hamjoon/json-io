package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentCoercedType(Class, Class)}.
 */
public class ReadOptionsBuilder_addPermanentCoercedType_3_STest {

    /** Simple source class used for coercion testing. */
    public static class Source {}

    /** Simple destination class used for coercion testing. */
    public static class Destination {}

    @Test
    public void testAddPermanentCoercedType() {
        // Register a permanent coercion from Source -> Destination
        ReadOptionsBuilder.addPermanentCoercedType(Source.class, Destination.class);

        // Build a fresh ReadOptions instance – it should contain the registered mapping
        ReadOptions options = new ReadOptionsBuilder().build();

        // Use the public accessor (if available) to obtain the map of coerced types
        Map<Class<?>, Class<?>> coercedMap = options.getCoercedTypes();

        // Verify that the map contains the expected entry
        assertNotNull("Coerced types map should not be null", coercedMap);
        assertEquals("Destination class should be registered for Source",
                Destination.class, coercedMap.get(Source.class));

        // Clean‑up: remove the entry from the static permanent map so other tests are not affected
        try {
            java.lang.reflect.Field staticField = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_COERCED_TYPES");
            staticField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Class<?>> permanentMap = (Map<Class<?>, Class<?>>) staticField.get(null);
            permanentMap.remove(Source.class);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to clean up permanent coerced types: " + e);
        }
    }
}
