package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentCoercedType_3_SBTest {

    @Test
    public void testAddPermanentCoercedType() throws Exception {
        // Arrange – choose source and destination classes
        Class<?> sourceClass = Integer.class;
        Class<?> destinationClass = String.class;

        // Access the private static map that stores permanent coerced types
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_COERCED_TYPES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) mapField.get(null);

        // Ensure a clean state before the test
        coercedMap.remove(sourceClass);
        assertFalse("Map should not contain the source class before the call", coercedMap.containsKey(sourceClass));

        // Act – add the permanent coerced type
        ReadOptionsBuilder.addPermanentCoercedType(sourceClass, destinationClass);

        // Assert – the map now contains the expected entry
        assertTrue("Map should contain the source class after the call", coercedMap.containsKey(sourceClass));
        assertEquals("Destination class should be correctly stored", destinationClass, coercedMap.get(sourceClass));

        // Clean‑up – remove the entry so other tests are not affected
        coercedMap.remove(sourceClass);
    }
}
