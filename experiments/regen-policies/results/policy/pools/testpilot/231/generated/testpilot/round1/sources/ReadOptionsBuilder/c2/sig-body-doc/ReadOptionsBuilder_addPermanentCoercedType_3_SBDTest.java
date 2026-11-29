package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentCoercedType_3_SBDTest {

    @Test
    public void testAddPermanentCoercedType() throws Exception {
        // Arrange – obtain the internal map that stores permanent coercions
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_COERCED_TYPES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) mapField.get(null);

        // Choose distinct source/destination classes for the test
        Class<?> source = java.util.ArrayList.class;
        Class<?> destination = java.util.LinkedList.class;

        // Ensure a clean state before the test runs
        coercedMap.remove(source);

        // Pre‑condition: the map must not already contain the source class
        assertFalse("Pre‑condition failed: map already contains source class", coercedMap.containsKey(source));

        // Act – add the permanent coercion
        ReadOptionsBuilder.addPermanentCoercedType(source, destination);

        // Assert – the map now contains the mapping and the value is correct
        assertTrue("Map should contain the source class after addition", coercedMap.containsKey(source));
        assertEquals("Destination class should be the one that was added", destination, coercedMap.get(source));

        // Clean‑up – remove the entry so other tests are not affected
        coercedMap.remove(source);
        assertFalse("Cleanup failed: map still contains source class", coercedMap.containsKey(source));
    }
}
