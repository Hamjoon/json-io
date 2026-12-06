package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_46_STest {

    @Test
    public void testCoerceClass() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String sourceClassName = "java.util.ArrayList";
        Class<?> destinationClass = java.util.LinkedList.class;

        // Act
        ReadOptionsBuilder returned = builder.coerceClass(sourceClassName, destinationClass);

        // Assert: the method should return the same builder instance (fluent API)
        assertSame("coerceClass should return the same builder instance for chaining", builder, returned);

        // Build the ReadOptions instance – the coerce‑class map lives inside the built object,
        // not directly on the builder in recent versions of json‑io.
        ReadOptions options = builder.build();

        // Assert: the internal coerce‑class map must contain the mapping we added
        try {
            Field mapField = ReadOptions.class.getDeclaredField("coerceClassMap");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Class<?>> coerceMap = (Map<String, Class<?>>) mapField.get(options);

            assertNotNull("Internal coerce‑class map should be instantiated", coerceMap);
            assertTrue("Map should contain the source class name as a key", coerceMap.containsKey(sourceClassName));
            assertEquals("Map should map the source class name to the destination class",
                    destinationClass, coerceMap.get(sourceClassName));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to access internal coerce‑class map via reflection: " + e);
        }
    }
}
