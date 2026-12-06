package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAlias_2_STest {

    // Simple class used for alias registration
    private static class SampleClass {
        // no content needed
    }

    @Test
    public void testAddPermanentAlias() throws Exception {
        // The alias we will register
        final String alias = "MySampleAlias";

        // Register the permanent alias via the public API
        WriteOptionsBuilder.addPermanentAlias(SampleClass.class, alias);

        // The permanent alias map is stored in JsonWriter, not in WriteOptionsBuilder.
        // JsonWriter defines a private static field named "PERMANENT_ALIASES".
        Field aliasField = JsonWriter.class.getDeclaredField("PERMANENT_ALIASES");
        aliasField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, String> permanentMap = (Map<Class<?>, String>) aliasField.get(null);

        // Verify that the map now contains the expected entry
        assertTrue("Permanent alias map should contain the SampleClass key",
                permanentMap.containsKey(SampleClass.class));
        assertEquals("Alias for SampleClass should match the one we added",
                alias, permanentMap.get(SampleClass.class));

        // Clean‑up: remove the entry so other tests are not affected
        permanentMap.remove(SampleClass.class);
    }
}
