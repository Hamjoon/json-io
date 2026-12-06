package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentCoercedType_3_SBTest {

    // Dummy classes used for the test
    public static class DummySource {}
    public static class DummyDestination {}

    @Test
    public void testAddPermanentCoercedType() throws Exception {
        // Obtain the private static map that stores the permanent coerced types
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_COERCED_TYPES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) mapField.get(null);

        // Ensure a clean state before the test
        coercedMap.remove(DummySource.class);

        // Verify the map does not contain the entry initially
        assertFalse("Map should not contain the source class before adding", coercedMap.containsKey(DummySource.class));

        // Call the method under test
        ReadOptionsBuilder.addPermanentCoercedType(DummySource.class, DummyDestination.class);

        // Verify that the entry has been added
        assertTrue("Map should contain the source class after adding", coercedMap.containsKey(DummySource.class));
        assertEquals("Destination class should be correctly stored", DummyDestination.class, coercedMap.get(DummySource.class));

        // Clean up to avoid side‑effects for other tests
        coercedMap.remove(DummySource.class);
    }
}
