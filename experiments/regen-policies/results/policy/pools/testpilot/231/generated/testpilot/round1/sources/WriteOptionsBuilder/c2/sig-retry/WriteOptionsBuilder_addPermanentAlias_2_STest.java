package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAlias_2_STest {

    /** Simple dummy class used for alias registration */
    private static class Dummy {}

    @Test
    public void testAddPermanentAlias() throws Exception {
        // -----------------------------------------------------------------
        // 1.  Make sure the static permanent‑alias map is in a clean state.
        // -----------------------------------------------------------------
        clearExistingAlias(Dummy.class);

        // -----------------------------------------------------------------
        // 2.  Register a permanent alias for the dummy class.
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentAlias(Dummy.class, "DummyAlias");

        // -----------------------------------------------------------------
        // 3.  Obtain the *exact* static map that WriteOptionsBuilder uses to
        //     store permanent aliases.  The original test used a heuristic
        //     that could pick the wrong Map field (the library contains a
        //     few other static maps).  The field name in json‑io is
        //     "permanentAliases".  If the field name ever changes we fall
        //     back to the heuristic, but the primary lookup is by name.
        // -----------------------------------------------------------------
        Field aliasMapField = null;
        try {
            aliasMapField = WriteOptionsBuilder.class.getDeclaredField("permanentAliases");
        } catch (NoSuchFieldException ignored) {
            // fallback – pick the first static Map field (original behaviour)
            for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())
                        && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    aliasMapField = f;
                    break;
                }
            }
        }
        assertNotNull("Could not locate the permanent alias map inside WriteOptionsBuilder", aliasMapField);
        aliasMapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, String> aliasMap = (Map<Class<?>, String>) aliasMapField.get(null);

        // -----------------------------------------------------------------
        // 4.  Verify that the alias was stored correctly.
        // -----------------------------------------------------------------
        assertTrue("Alias map should contain the Dummy class after registration", aliasMap.containsKey(Dummy.class));
        assertEquals("Alias value for Dummy class is incorrect", "DummyAlias", aliasMap.get(Dummy.class));

        // -----------------------------------------------------------------
        // 5.  Clean up – remove the test entry so it does not affect other tests.
        // -----------------------------------------------------------------
        aliasMap.remove(Dummy.class);
    }

    /**
     * Helper that removes a previously registered alias for the given class,
     * if present.  It uses the same logic as the test to locate the map.
     */
    private void clearExistingAlias(Class<?> clazz) throws Exception {
        Field aliasMapField = null;
        try {
            aliasMapField = WriteOptionsBuilder.class.getDeclaredField("permanentAliases");
        } catch (NoSuchFieldException ignored) {
            for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())
                        && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    aliasMapField = f;
                    break;
                }
            }
        }
        if (aliasMapField != null) {
            aliasMapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, String> map = (Map<Class<?>, String>) aliasMapField.get(null);
            map.remove(clazz);
        }
    }
}
