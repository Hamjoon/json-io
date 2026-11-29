package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentCoercedType_3_SBDTest {

    // Dummy classes used only for this test
    private static class SourceClass {}
    private static class DestinationClass {}

    @Test
    public void testAddPermanentCoercedType() throws Exception {
        // Ensure the map does not already contain our test entry
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_COERCED_TYPES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) mapField.get(null);
        coercedMap.remove(SourceClass.class); // clean any previous state

        assertFalse("Pre‑condition: map should not contain the source class",
                coercedMap.containsKey(SourceClass.class));

        // Call the method under test
        ReadOptionsBuilder.addPermanentCoercedType(SourceClass.class, DestinationClass.class);

        // Verify that the mapping was added
        assertTrue("Map should contain the source class after addition",
                coercedMap.containsKey(SourceClass.class));
        assertEquals("Destination class should be correctly stored",
                DestinationClass.class, coercedMap.get(SourceClass.class));

        // Clean up to avoid side‑effects for other tests
        coercedMap.remove(SourceClass.class);
        assertFalse("Cleanup: map should no longer contain the source class",
                coercedMap.containsKey(SourceClass.class));
    }
}
