package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentCoercedType_3_SDTest {

    @Test
    public void testAddPermanentCoercedType() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // The source class we want to coerce (an immutable empty list implementation)
        Class<?> sourceClass = Collections.emptyList().getClass();
        // The destination class we want to coerce to (a mutable ArrayList)
        Class<?> destinationClass = ArrayList.class;

        // Act: add the permanent coercion
        builder.addPermanentCoercedType(sourceClass, destinationClass);

        // Use reflection to obtain the internal map that stores permanent coercions
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("permanentCoercedTypes");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) mapField.get(builder);

        // Assert: the map contains exactly the entry we added
        assertNotNull("The permanent coerced types map should not be null", coercedMap);
        assertEquals("The map should contain exactly one entry", 1, coercedMap.size());
        assertTrue("The map should contain the source class as a key", coercedMap.containsKey(sourceClass));
        assertEquals("The source class should map to the destination class",
                destinationClass, coercedMap.get(sourceClass));
    }
}
