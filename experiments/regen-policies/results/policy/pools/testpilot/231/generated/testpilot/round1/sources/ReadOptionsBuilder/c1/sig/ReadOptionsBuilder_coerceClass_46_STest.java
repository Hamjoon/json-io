package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_46_STest {

    @Test
    public void testCoerceClass() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a class coercion mapping
        builder.coerceClass("java.util.ArrayList", java.util.LinkedList.class);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the internal class coercion map contains the expected entry
        Map<String, Class<?>> coercions = options.getClassCoercions();
        assertNotNull("Class coercion map should not be null", coercions);
        assertEquals("Exactly one coercion entry should be present", 1, coercions.size());
        assertTrue("Coercion map should contain the source class name",
                coercions.containsKey("java.util.ArrayList"));
        assertSame("Destination class should be LinkedList",
                java.util.LinkedList.class,
                coercions.get("java.util.ArrayList"));
    }
}
