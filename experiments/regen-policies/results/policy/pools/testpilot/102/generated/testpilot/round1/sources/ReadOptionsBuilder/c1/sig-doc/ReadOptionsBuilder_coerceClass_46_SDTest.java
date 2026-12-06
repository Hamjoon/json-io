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

        // Use reflection to inspect the private map that stores the coercions
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("coerceClassMap");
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
