package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_7_SDUTest {

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // -----------------------------------------------------------------
        // Obtain the private static map that stores the permanent non‑standard getters.
        // The field name in json‑io is PERMANENT_NON_STANDARD_GETTERS.
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_NON_STANDARD_GETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> permanentMap =
                (Map<Class<?>, Map<String, String>>) mapField.get(null);

        // Ensure a clean state for the test class (Instant) before we start.
        permanentMap.remove(Instant.class);

        // -----------------------------------------------------------------
        // Call the method under test.
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonStandardGetter(Instant.class, "second", "getEpochSecond");

        // -----------------------------------------------------------------
        // Verify that the map now contains the expected entry.
        // -----------------------------------------------------------------
        assertTrue("Map should contain the test class after addition", permanentMap.containsKey(Instant.class));
        Map<String, String> inner = permanentMap.get(Instant.class);
        assertNotNull("Inner map for the test class must not be null", inner);
        assertEquals("Method name should be stored correctly", "getEpochSecond", inner.get("second"));

        // -----------------------------------------------------------------
        // Clean up – remove the entry so other tests are not affected.
        // -----------------------------------------------------------------
        permanentMap.remove(Instant.class);
        assertFalse("Map should be clean after removal", permanentMap.containsKey(Instant.class));
    }
}
