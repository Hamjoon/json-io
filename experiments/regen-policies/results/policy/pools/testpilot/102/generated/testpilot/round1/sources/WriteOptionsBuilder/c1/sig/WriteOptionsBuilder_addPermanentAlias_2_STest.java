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

        // Register the permanent alias
        WriteOptionsBuilder.addPermanentAlias(SampleClass.class, alias);

        // Locate the private static map that holds permanent aliases.
        // The field name in json‑io is "permanentAliases" (lower‑case) but we also try the
        // all‑caps variant to be robust against implementation changes.
        Field aliasField;
        try {
            aliasField = WriteOptionsBuilder.class.getDeclaredField("permanentAliases");
        } catch (NoSuchFieldException e) {
            aliasField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_ALIASES");
        }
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
