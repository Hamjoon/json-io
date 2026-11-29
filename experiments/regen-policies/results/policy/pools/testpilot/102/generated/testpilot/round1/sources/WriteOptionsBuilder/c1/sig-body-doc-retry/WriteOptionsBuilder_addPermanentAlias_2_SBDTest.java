package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAlias_2_SBDTest {

    /** Simple class used only for this test. */
    static class SampleClass {}

    @Test
    public void testAddPermanentAlias() throws Exception {
        // -----------------------------------------------------------------
        // 1. Obtain the private static map that stores permanent aliases.
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseMap = (Map<String, String>) mapField.get(null);

        // Preserve any existing entry for the test class so we can restore it later.
        String original = baseMap.remove(SampleClass.class.getName());

        try {
            // -------------------------------------------------------------
            // 2. Register a permanent alias for SampleClass.
            // -------------------------------------------------------------
            WriteOptionsBuilder.addPermanentAlias(SampleClass.class, "SampleAlias");

            // -------------------------------------------------------------
            // 3. Build a fresh WriteOptions instance – it should contain the
            //    permanent alias automatically.
            // -------------------------------------------------------------
            WriteOptionsBuilder builder = new WriteOptionsBuilder();   // public ctor in json‑io
            WriteOptions options = builder.build();

            // -------------------------------------------------------------
            // 4. Verify that the alias map inside WriteOptions contains the entry.
            // -------------------------------------------------------------
            // WriteOptions does not expose a public getter for the alias map,
            // so we obtain it via reflection.
            Field aliasField = WriteOptions.class.getDeclaredField("aliasMap");
            aliasField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> aliasMap = (Map<String, String>) aliasField.get(options);

            assertNotNull("Alias map must not be null", aliasMap);
            assertEquals("Permanent alias should be present",
                    "SampleAlias",
                    aliasMap.get(SampleClass.class.getName()));
        } finally {
            // -----------------------------------------------------------------
            // 5. Restore the original state of the static map to avoid side‑effects.
            // -----------------------------------------------------------------
            if (original != null) {
                baseMap.put(SampleClass.class.getName(), original);
            } else {
                baseMap.remove(SampleClass.class.getName());
            }
        }
    }
}
