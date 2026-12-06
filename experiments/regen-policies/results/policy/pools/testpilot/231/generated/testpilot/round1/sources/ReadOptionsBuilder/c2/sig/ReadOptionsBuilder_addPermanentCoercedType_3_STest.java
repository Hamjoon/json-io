package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentCoercedType_3_STest {

    // Dummy source and destination classes for the coercion test
    private static class SourceDummy {}
    private static class DestinationDummy {}

    @Test
    public void testAddPermanentCoercedType() throws Exception {
        // Obtain the private static map that holds permanent coerced types
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_COERCED_TYPES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> permanentMap = (Map<Class<?>, Class<?>>) mapField.get(null);

        // Preserve any existing entry for the source class so we can restore it later
        Class<?> previous = permanentMap.remove(SourceDummy.class);

        try {
            // Ensure the map does not already contain the test entry
            assertFalse("Map should not contain the test source before adding",
                    permanentMap.containsKey(SourceDummy.class));

            // Call the method under test
            ReadOptionsBuilder.addPermanentCoercedType(SourceDummy.class, DestinationDummy.class);

            // Verify that the mapping was added correctly
            assertTrue("Map should contain the source after adding", permanentMap.containsKey(SourceDummy.class));
            assertEquals("Destination class should be correctly mapped",
                    DestinationDummy.class, permanentMap.get(SourceDummy.class));
        } finally {
            // Clean‑up: restore the original state to avoid side‑effects for other tests
            if (previous != null) {
                permanentMap.put(SourceDummy.class, previous);
            } else {
                permanentMap.remove(SourceDummy.class);
            }
        }
    }
}
