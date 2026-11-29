package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.LinkedList;
import java.util.HashSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_45_STest {

    @Test
    public void testCoerceClass() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a coercion mapping and verify the fluent return value
        ReadOptionsBuilder returned = builder.coerceClass("java.util.ArrayList", LinkedList.class);
        assertSame("coerceClass should return the same builder instance for chaining", builder, returned);

        // Add a second mapping for the same source to test overriding behaviour
        builder.coerceClass("java.util.ArrayList", HashSet.class);

        // Build the ReadOptions instance (the map lives in the builder, not in ReadOptions)
        ReadOptions options = builder.build();

        // Use reflection to access the private classCoercions map inside ReadOptionsBuilder
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("classCoercions");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> classCoercions = (Map<String, Class<?>>) mapField.get(builder);

        // Assert: the map contains exactly one entry and it maps to the last supplied class
        assertNotNull("classCoercions map should not be null", classCoercions);
        assertEquals("There should be exactly one coercion entry", 1, classCoercions.size());
        assertTrue("Map should contain the source class name as key", classCoercions.containsKey("java.util.ArrayList"));
        assertEquals("The destination class should be the last one supplied (HashSet)",
                HashSet.class, classCoercions.get("java.util.ArrayList"));
    }
}
