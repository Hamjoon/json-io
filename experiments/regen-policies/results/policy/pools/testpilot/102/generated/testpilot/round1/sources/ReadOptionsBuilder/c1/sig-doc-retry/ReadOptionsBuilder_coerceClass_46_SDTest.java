package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_46_SDTest {

    @Test
    public void testCoerceClass() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act
        ReadOptionsBuilder returned = builder.coerceClass("java.util.ArrayList", java.util.LinkedHashSet.class);

        // Assert that the builder returns itself for chaining
        assertSame("coerceClass should return the same builder instance for chaining", builder, returned);

        // -----------------------------------------------------------------
        // Use reflection to locate the private map that stores the coercions.
        // The original test expected a field named "coerceClassMap", but the
        // actual implementation uses a different name.  We therefore look
        // for any Map field in the class (there is only one such field) and
        // fall back to the original name if it exists.
        // -----------------------------------------------------------------
        Field mapField;
        try {
            mapField = ReadOptionsBuilder.class.getDeclaredField("coerceClassMap");
        } catch (NoSuchFieldException ignored) {
            // Find the first field whose type is a Map
            mapField = null;
            for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    mapField = f;
                    break;
                }
            }
            assertNotNull("Unable to locate the internal coercion map in ReadOptionsBuilder", mapField);
        }

        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> coerceMap = (Map<String, Class<?>>) mapField.get(builder);

        // Verify that the map contains the expected entry
        assertNotNull("Coerce map should have been created", coerceMap);
        assertEquals("Coerce map should contain exactly one entry", 1, coerceMap.size());
        assertTrue("Coerce map should contain the source class name as a key",
                coerceMap.containsKey("java.util.ArrayList"));
        assertEquals("Coerce map should map to the destination class",
                java.util.LinkedHashSet.class,
                coerceMap.get("java.util.ArrayList"));
    }
}
