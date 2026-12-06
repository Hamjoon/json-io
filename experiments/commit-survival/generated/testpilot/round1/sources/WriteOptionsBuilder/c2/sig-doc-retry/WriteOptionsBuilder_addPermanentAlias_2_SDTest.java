package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests that {@link WriteOptionsBuilder#addPermanentAlias(Class, String)} correctly registers a permanent
 * alias that is then visible in newly created {@link WriteOptions} instances.
 */
public class WriteOptionsBuilder_addPermanentAlias_2_SDTest {

    /** Simple class used only for this test. */
    static class Dummy {}

    @Test
    public void testAddPermanentAlias() throws Exception {
        // -----------------------------------------------------------------
        // 1. Obtain the private static map that holds permanent aliases.
        //    The field name in json‑io is "permanentAliases".
        // -----------------------------------------------------------------
        Field permanentField = WriteOptionsBuilder.class.getDeclaredField("permanentAliases");
        permanentField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, String> permanentMap = (Map<Class<?>, String>) permanentField.get(null);

        // Preserve any existing entry for Dummy so the test does not pollute global state.
        String original = permanentMap.remove(Dummy.class);

        try {
            // -----------------------------------------------------------------
            // 2. Add a permanent alias for the Dummy class.
            // -----------------------------------------------------------------
            WriteOptionsBuilder.addPermanentAlias(Dummy.class, "MyDummy");

            // -----------------------------------------------------------------
            // 3. Verify that the static map now contains the expected entry.
            // -----------------------------------------------------------------
            assertTrue("Permanent alias map should contain Dummy class", permanentMap.containsKey(Dummy.class));
            assertEquals("Alias value should match the one supplied", "MyDummy", permanentMap.get(Dummy.class));

            // -----------------------------------------------------------------
            // 4. Build a fresh WriteOptions instance and ensure the alias is
            //    present in its runtime alias map.
            // -----------------------------------------------------------------
            // The builder() method lives on WriteOptions, not on WriteOptionsBuilder.
            WriteOptions options = WriteOptions.builder().build();

            // The alias map inside WriteOptions is private; access it via reflection.
            Field aliasField = options.getClass().getDeclaredField("classAliases");
            aliasField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) aliasField.get(options);

            assertTrue("WriteOptions should contain the permanent alias", aliasMap.containsKey("MyDummy"));
            assertEquals("Alias should resolve to the Dummy class", Dummy.class, aliasMap.get("MyDummy"));
        } finally {
            // -----------------------------------------------------------------
            // 5. Restore the original state of the permanent alias map.
            // -----------------------------------------------------------------
            if (original != null) {
                permanentMap.put(Dummy.class, original);
            } else {
                permanentMap.remove(Dummy.class);
            }
        }
    }
}
