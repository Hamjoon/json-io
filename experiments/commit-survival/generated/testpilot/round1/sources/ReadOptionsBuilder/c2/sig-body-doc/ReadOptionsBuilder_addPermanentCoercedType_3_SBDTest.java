package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentCoercedType_3_SBDTest {

    // Simple dummy classes for testing coercion mapping
    public static class SourceClass {}
    public static class DestinationClass {}

    @Test
    public void testAddPermanentCoercedType() throws Exception {
        // Obtain the private static map that holds permanent coercions
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_COERCED_TYPES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) mapField.get(null);

        // Ensure a clean state before the test
        coercedMap.clear();

        // Verify map is initially empty
        assertTrue("Map should be empty before adding", coercedMap.isEmpty());

        // Add a permanent coercion
        ReadOptionsBuilder.addPermanentCoercedType(SourceClass.class, DestinationClass.class);

        // Verify the map now contains the expected entry
        assertEquals("Map should contain exactly one entry after addition",
                     1, coercedMap.size());
        assertTrue("Map should contain the source class as a key",
                   coercedMap.containsKey(SourceClass.class));
        assertEquals("The value for the source class should be the destination class",
                     DestinationClass.class, coercedMap.get(SourceClass.class));

        // Add a second coercion for a different source to ensure map handling works
        class AnotherSource {}
        class AnotherDestination {}
        ReadOptionsBuilder.addPermanentCoercedType(AnotherSource.class, AnotherDestination.class);

        assertEquals("Map should contain two entries after second addition",
                     2, coercedMap.size());
        assertEquals("Second entry should map correctly",
                     AnotherDestination.class, coercedMap.get(AnotherSource.class));

        // Re‑add the original source with a different destination to verify replacement
        class AlternateDestination {}
        ReadOptionsBuilder.addPermanentCoercedType(SourceClass.class, AlternateDestination.class);

        assertEquals("Map size should remain two after replacing an existing key",
                     2, coercedMap.size());
        assertEquals("SourceClass should now map to the new destination",
                     AlternateDestination.class, coercedMap.get(SourceClass.class));
    }
}
