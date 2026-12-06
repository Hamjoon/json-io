package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_46_STest {

    @Test
    public void testCoerceClass() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a class coercion mapping
        builder.coerceClass("java.util.ArrayList", java.util.LinkedList.class);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the internal class coercion map contains the expected entry.
        // The map is stored in a private field named "classCoercions" inside ReadOptions.
        Field field = ReadOptions.class.getDeclaredField("classCoercions");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> coercions = (Map<String, Class<?>>) field.get(options);

        assertNotNull("Class coercion map should not be null", coercions);
        assertEquals("Exactly one coercion entry should be present", 1, coercions.size());
        assertTrue("Coercion map should contain the source class name",
                coercions.containsKey("java.util.ArrayList"));
        assertSame("Destination class should be LinkedList",
                java.util.LinkedList.class,
                coercions.get("java.util.ArrayList"));
    }
}
