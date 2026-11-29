package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_46_SDTest {

    @Test
    public void testCoerceClass() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: register a coercion and capture the returned builder
        ReadOptionsBuilder returned = builder.coerceClass("java.util.ArrayList", java.util.LinkedHashSet.class);

        // Assert: the method returns the same builder (fluent API)
        assertSame("coerceClass should return the same builder instance for chaining", builder, returned);

        // Locate the internal map that stores the coercion definitions.
        // The exact field name is not part of the public API, so we locate the first Map<String,Class<?>> field.
        Field mapField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the internal coercion map in ReadOptionsBuilder", mapField);

        // Make the field accessible and read its contents.
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> coercionMap = (Map<String, Class<?>>) mapField.get(builder);
        assertNotNull("Coercion map should not be null after registration", coercionMap);

        // Verify that the map contains exactly the entry we added.
        assertEquals("Coercion map should contain exactly one entry", 1, coercionMap.size());
        assertTrue("Coercion map should contain the source class name as a key",
                coercionMap.containsKey("java.util.ArrayList"));
        assertSame("Coercion map should map to the destination class we supplied",
                java.util.LinkedHashSet.class,
                coercionMap.get("java.util.ArrayList"));
    }
}
