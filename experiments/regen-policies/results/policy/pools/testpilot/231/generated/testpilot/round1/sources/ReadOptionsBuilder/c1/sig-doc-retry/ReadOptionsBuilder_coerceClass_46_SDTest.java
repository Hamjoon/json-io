package com.cedarsoftware.io;

import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_46_SDTest {

    @Test
    public void testCoerceClass() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a coercion and verify the builder is returned for chaining
        ReadOptionsBuilder returned = builder.coerceClass("java.util.ArrayList", java.util.LinkedList.class);
        assertSame("coerceClass should return the same builder instance for chaining", builder, returned);

        // Add a second coercion to ensure the internal map can hold multiple entries
        builder.coerceClass("java.util.HashMap", java.util.LinkedHashMap.class);

        // Retrieve the map of class coercions via the public accessor
        Map<String, Class<?>> coercions = builder.getClassCoercions();

        // Assert: the map contains both entries with the correct destination classes
        assertEquals("There should be exactly two class coercions registered", 2, coercions.size());
        assertEquals("ArrayList should be coerced to LinkedList",
                java.util.LinkedList.class, coercions.get("java.util.ArrayList"));
        assertEquals("HashMap should be coerced to LinkedHashMap",
                java.util.LinkedHashMap.class, coercions.get("java.util.HashMap"));
    }
}
