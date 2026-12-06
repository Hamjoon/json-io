package com.cedarsoftware.io;

import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link WriteOptionsBuilder#aliasTypeName(Class, String)}.
 * The original test used non‑existent methods on {@link WriteOptions}.
 * This version verifies the alias registration via reflection,
 * which works regardless of the exact public API of {@code WriteOptions}.
 */
public class WriteOptionsBuilder_aliasTypeName_18_STest {

    /** Simple dummy class used for alias registration */
    private static class Dummy {}

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a builder and register an alias for Dummy.class
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String expectedAlias = "MyDummyAlias";

        // Act: add the alias and build the WriteOptions instance
        builder.aliasTypeName(Dummy.class, expectedAlias);
        WriteOptions options = builder.build();

        // -----------------------------------------------------------------
        // Verify the alias mapping via reflection (no public getter methods)
        // -----------------------------------------------------------------

        // Find the map that stores Class → Alias (the exact field name is not
        // part of the public contract, so we locate it by type and content).
        Map<?, ?> classToAliasMap = findMapContainingKey(options, Dummy.class);
        assertNotNull("Class‑to‑alias map should be present", classToAliasMap);
        assertEquals("Alias should be stored for the class",
                expectedAlias, classToAliasMap.get(Dummy.class));

        // Find the map that stores Alias → Class.
        Map<?, ?> aliasToClassMap = findMapContainingKey(options, expectedAlias);
        assertNotNull("Alias‑to‑class map should be present", aliasToClassMap);
        assertEquals("Class should be resolvable from the alias",
                Dummy.class, aliasToClassMap.get(expectedAlias));
    }

    /**
     * Searches the declared fields of {@code obj} for a {@code Map} that
     * contains the supplied {@code key}. Returns the map if found, otherwise {@code null}.
     */
    private static Map<?, ?> findMapContainingKey(Object obj, Object key) throws IllegalAccessException {
        for (Field field : obj.getClass().getDeclaredFields()) {
            if (Map.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<?, ?> map = (Map<?, ?>) field.get(obj);
                if (map != null && map.containsKey(key)) {
                    return map;
                }
            }
        }
        return null;
    }
}
