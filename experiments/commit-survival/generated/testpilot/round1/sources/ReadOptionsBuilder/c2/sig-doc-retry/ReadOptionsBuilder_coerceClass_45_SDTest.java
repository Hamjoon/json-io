package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_45_SDTest {

    @Test
    public void testCoerceClass() {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – add a coercion mapping and capture the returned builder
        ReadOptionsBuilder returned = builder.coerceClass(
                "java.util.ArrayList",
                java.util.LinkedList.class);

        // Assert – the method returns the same builder (fluent API)
        assertSame("coerceClass should return the same builder instance for chaining",
                builder, returned);

        // Build the options to inspect the internal map
        ReadOptions options = builder.build();

        // Assert – the internal map contains the expected entry
        try {
            Field mapField = ReadOptions.class.getDeclaredField("coerceClassMap");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Class<?>> coerceMap = (Map<String, Class<?>>) mapField.get(options);

            assertNotNull("coerceClassMap should have been created", coerceMap);
            assertEquals("The map should contain the supplied coercion",
                    java.util.LinkedList.class,
                    coerceMap.get("java.util.ArrayList"));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access coerceClassMap via reflection: " + e);
        }
    }
}
