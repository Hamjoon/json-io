package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentCoercedType_3_SBDTest {

    // Dummy classes used only for this test to avoid colliding with any existing permanent coercions
    private static class SourceDummy {}
    private static class DestDummy {}

    @Test
    public void testAddPermanentCoercedType() throws Exception {
        // Obtain the private static map that stores permanent coercions
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_COERCED_TYPES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) mapField.get(null);

        // Ensure the map does not already contain our test entry
        assertFalse("Pre‑condition failed: map already contains test key", coercedMap.containsKey(SourceDummy.class));

        int sizeBefore = coercedMap.size();

        // Call the method under test
        ReadOptionsBuilder.addPermanentCoercedType(SourceDummy.class, DestDummy.class);

        // Verify that the entry was added
        assertTrue("Map should contain the source class after addition", coercedMap.containsKey(SourceDummy.class));
        assertEquals("Destination class should be correctly stored", DestDummy.class, coercedMap.get(SourceDummy.class));
        assertEquals("Map size should increase by one", sizeBefore + 1, coercedMap.size());

        // Clean up: remove the test entry so it does not affect other tests
        coercedMap.remove(SourceDummy.class);
        assertFalse("Cleanup failed: map still contains test key", coercedMap.containsKey(SourceDummy.class));
    }
}
