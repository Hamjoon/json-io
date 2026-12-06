package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentCoercedType_3_STest {

    // Dummy source and destination types used for the test
    public static class SourceType {}
    public static class DestinationType {}

    @Test
    public void testAddPermanentCoercedType() throws Exception {
        // Obtain the private static map that holds the permanent coerced types.
        // In json‑io the field is named PERMANENT_COERCED_TYPES (all caps).
        Field mapField = MetaUtils.class.getDeclaredField("PERMANENT_COERCED_TYPES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) mapField.get(null);

        // Save any existing mapping for the test key so we can restore it later.
        Class<?> previous = coercedMap.remove(SourceType.class);
        try {
            assertNull("Map should not contain the test key before the call", coercedMap.get(SourceType.class));

            // Call the method under test.
            ReadOptionsBuilder.addPermanentCoercedType(SourceType.class, DestinationType.class);

            // Verify that the mapping was added correctly.
            Class<?> mapped = coercedMap.get(SourceType.class);
            assertNotNull("Mapping should have been added", mapped);
            assertEquals("Destination type should be stored for the source type",
                         DestinationType.class, mapped);
        } finally {
            // Restore original state to avoid side‑effects for other tests.
            if (previous != null) {
                coercedMap.put(SourceType.class, previous);
            } else {
                coercedMap.remove(SourceType.class);
            }
        }
    }
}
