package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAlias_2_STest {

    // Simple test class to use as a key for the alias map
    private static class Dummy {}

    /**
     * Retrieves the static permanent‑alias map from {@link WriteOptionsBuilder}.
     * The field name has changed across versions (e.g. {@code permanentAliases},
     * {@code PERMANENT_ALIASES}, {@code permanentAliasMap}, etc.). This helper
     * tries the known possibilities and falls back to the first {@code Map}
     * field it finds.
     *
     * @return the static {@code Map<Class<?>,String>} used by WriteOptionsBuilder
     * @throws ReflectiveOperationException if the map cannot be located
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, String> getPermanentAliasMap() throws ReflectiveOperationException {
        Class<?> clazz = WriteOptionsBuilder.class;
        String[] possibleNames = {"permanentAliases", "PERMANENT_ALIASES", "permanentAliasMap", "PERMANENT_ALIAS_MAP"};
        for (String name : possibleNames) {
            try {
                Field f = clazz.getDeclaredField(name);
                f.setAccessible(true);
                return (Map<Class<?>, String>) f.get(null);
            } catch (NoSuchFieldException ignored) {
                // try next name
            }
        }
        // As a last resort, locate the first static field of type Map
        for (Field f : clazz.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType()) && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                f.setAccessible(true);
                return (Map<Class<?>, String>) f.get(null);
            }
        }
        throw new NoSuchFieldException("Unable to locate the permanent alias map in WriteOptionsBuilder");
    }

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Obtain the internal map (clean it up before the test)
        Map<Class<?>, String> aliasMap = getPermanentAliasMap();
        aliasMap.remove(Dummy.class);

        // Add a permanent alias for Dummy.class
        WriteOptionsBuilder.addPermanentAlias(Dummy.class, "MyDummyAlias");

        // Verify that the alias was stored correctly
        assertTrue("Alias map should contain the Dummy class", aliasMap.containsKey(Dummy.class));
        assertEquals("Alias value should match the one supplied",
                "MyDummyAlias", aliasMap.get(Dummy.class));

        // Clean up so other tests are not affected
        aliasMap.remove(Dummy.class);
    }
}
