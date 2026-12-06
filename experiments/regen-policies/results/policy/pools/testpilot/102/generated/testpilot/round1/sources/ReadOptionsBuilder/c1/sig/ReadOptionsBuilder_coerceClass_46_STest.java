package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.LinkedList;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_46_STest {

    @Test
    public void testCoerceClass() throws Exception {
        // Arrange: create a builder and define a source class name and a destination class
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String sourceClassName = "java.util.ArrayList";
        Class<?> destClass = LinkedList.class;

        // Act: invoke coerceClass and capture the returned builder (should be the same instance)
        ReadOptionsBuilder returnedBuilder = builder.coerceClass(sourceClassName, destClass);

        // Assert: the method returns the same builder (fluent API)
        assertSame("coerceClass should return the same builder instance", builder, returnedBuilder);

        // Build the ReadOptions to inspect the internal coerce class map
        Object readOptions = builder.build(); // ReadOptions is package‑private, use Object

        // Use reflection to access the private coerceClassMap field inside ReadOptions
        Field mapField = readOptions.getClass().getDeclaredField("coerceClassMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> coerceMap = (Map<String, Class<?>>) mapField.get(readOptions);

        // Verify that the map contains exactly one entry with the expected key/value
        assertNotNull("coerceClassMap should not be null", coerceMap);
        assertEquals("coerceClassMap should contain exactly one entry", 1, coerceMap.size());
        assertTrue("coerceClassMap should contain the source class name as key",
                coerceMap.containsKey(sourceClassName));
        assertEquals("coerceClassMap should map to the destination class",
                destClass, coerceMap.get(sourceClassName));
    }
}
