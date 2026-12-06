package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.LinkedList;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_46_SDTest {

    @Test
    public void testCoerceClass() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: register a coercion and capture the returned builder
        ReadOptionsBuilder returned = builder.coerceClass("java.util.ArrayList", LinkedList.class);

        // Assert: the method returns the same builder instance (fluent API)
        assertSame("coerceClass should return the same builder for chaining", builder, returned);

        // Build the ReadOptions instance that holds the internal configuration
        ReadOptions options = builder.build();

        // Use reflection to obtain the private map that stores class coercions
        Field mapField = ReadOptions.class.getDeclaredField("classCoercions");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> coercions = (Map<String, Class<?>>) mapField.get(options);

        // Verify that the map contains the expected entry
        assertNotNull("Class coercion map should not be null", coercions);
        assertTrue("Class coercion map should contain the source class name",
                coercions.containsKey("java.util.ArrayList"));
        assertEquals("Destination class should be LinkedList.class",
                LinkedList.class, coercions.get("java.util.ArrayList"));
    }
}
