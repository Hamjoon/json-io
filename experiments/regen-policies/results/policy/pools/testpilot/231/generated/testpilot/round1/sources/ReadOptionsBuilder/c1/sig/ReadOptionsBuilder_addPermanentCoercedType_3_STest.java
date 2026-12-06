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

        // The internal map of coerced types is private; obtain it via reflection
        try {
            java.lang.reflect.Field field = ReadOptions.class.getDeclaredField("coercedTypes");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) field.get(options);

            // Verify that the map contains the expected entry
            assertNotNull("Coerced types map should not be null", coercedMap);
            assertEquals("Destination class should be registered for Source",
                    Destination.class, coercedMap.get(Source.class));

            // Clean‑up: remove the entry so other tests are not affected
            coercedMap.remove(Source.class);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access coercedTypes field via reflection: " + e);
        }
    }
}
