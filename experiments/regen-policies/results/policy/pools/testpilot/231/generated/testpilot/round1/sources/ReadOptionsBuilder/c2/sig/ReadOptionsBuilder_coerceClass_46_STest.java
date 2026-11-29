package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Map;
import java.util.LinkedList;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_46_STest {

    @Test
    public void testCoerceClass() {
        // Arrange: create a builder and define a coercion from a source class name to a destination class.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        String sourceClassName = "java.util.ArrayList";
        Class<?> destinationClass = LinkedList.class;

        // Act: register the coercion and build the ReadOptions instance.
        builder.coerceClass(sourceClassName, destinationClass);
        ReadOptions options = builder.build();

        // Assert: the built ReadOptions must contain the mapping we registered.
        Map<String, Class<?>> coercionMap = options.getCoerceClassMap();
        assertNotNull("Coercion map should not be null", coercionMap);
        assertTrue("Coercion map should contain the source class name",
                coercionMap.containsKey(sourceClassName));
        assertEquals("Destination class should be the one we registered",
                destinationClass, coercionMap.get(sourceClassName));
    }
}
