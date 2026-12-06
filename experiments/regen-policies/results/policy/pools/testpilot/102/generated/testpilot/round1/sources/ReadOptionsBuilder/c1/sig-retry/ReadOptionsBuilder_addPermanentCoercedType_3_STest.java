package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentCoercedType(Class, Class)}.
 */
public class ReadOptionsBuilder_addPermanentCoercedType_3_STest {

    // Simple source and destination types used only for this test
    private static class Source {}
    private static class Destination {}

    /**
     * Retrieves the private static {@code PERMANENT_COERCED_TYPES} map from {@link MetaUtils}
     * via reflection.
     *
     * @return the map that holds permanent coercion definitions
     * @throws RuntimeException if the reflective access fails
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Class<?>> getPermanentCoercedTypesMap() {
        try {
            Field field = MetaUtils.class.getDeclaredField("PERMANENT_COERCED_TYPES");
            field.setAccessible(true);
            return (Map<Class<?>, Class<?>>) field.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access PERMANENT_COERCED_TYPES map", e);
        }
    }

    @Test
    public void testAddPermanentCoercedType() {
        Map<Class<?>, Class<?>> permanentMap = getPermanentCoercedTypesMap();

        // Ensure a clean state before the test runs
        permanentMap.remove(Source.class);
        assertFalse("Pre‑condition: map must not contain the source class",
                permanentMap.containsKey(Source.class));

        // Exercise the method under test
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addPermanentCoercedType(Source.class, Destination.class);

        // Verify that the permanent coercion map now contains the expected entry
        assertThat("Permanent coercion map should contain the new mapping",
                permanentMap,
                Matchers.hasEntry(Source.class, Destination.class));

        // Clean up to avoid side‑effects for other tests
        permanentMap.remove(Source.class);
    }
}
