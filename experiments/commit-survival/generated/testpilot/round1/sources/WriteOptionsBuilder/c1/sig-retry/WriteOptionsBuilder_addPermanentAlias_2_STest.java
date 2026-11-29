package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAlias_2_STest {

    // a simple dummy class used only for the alias test
    private static class Dummy {}

    @Test
    public void testAddPermanentAlias() throws Exception {
        // The field name in WriteOptionsBuilder is PERMANENT_ALIASES (uppercase)
        Field aliasField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_ALIASES");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, String> aliasMap = (Map<Class<?>, String>) aliasField.get(null);

        // Preserve the original state so we can restore it after the test
        int originalSize = aliasMap.size();
        String originalValue = aliasMap.get(Dummy.class); // remember any existing entry

        // Ensure a clean start for this test
        aliasMap.remove(Dummy.class);

        try {
            // First alias registration
            WriteOptionsBuilder.addPermanentAlias(Dummy.class, "FirstAlias");
            assertEquals("FirstAlias", aliasMap.get(Dummy.class));

            // Register a second alias for the same class – it should overwrite the first
            WriteOptionsBuilder.addPermanentAlias(Dummy.class, "SecondAlias");
            assertEquals("SecondAlias", aliasMap.get(Dummy.class));
        } finally {
            // Restore the map to its original state to avoid side‑effects for other tests
            if (originalValue != null) {
                aliasMap.put(Dummy.class, originalValue);
            } else {
                aliasMap.remove(Dummy.class);
            }
            assertEquals(originalSize, aliasMap.size());
        }
    }
}
