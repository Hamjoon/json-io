package com.cedarsoftware.io;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_36_SBDTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map with two alias entries
        Map<String, String> original = new HashMap<>();
        original.put("java.util.Date", "DateAlias");
        original.put("java.lang.Integer", "IntAlias");

        // Create the builder and invoke aliasTypeNames
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.aliasTypeNames(original);

        // The method should return the same builder for chaining
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // Obtain the internal alias map from the built ReadOptions instance
        ReadOptions readOptions = builder.build();
        Map<String, String> internal = getInternalAliasMap(readOptions);

        // Verify that the internal map contains a copy of the original entries
        assertEquals("Internal alias map should contain exactly two entries", 2, internal.size());
        assertEquals("DateAlias", internal.get("java.util.Date"));
        assertEquals("IntAlias", internal.get("java.lang.Integer"));

        // Mutate the original map after the call
        original.put("java.lang.String", "StrAlias");
        original.remove("java.util.Date");

        // The builder's internal map must remain unchanged (defensive copy)
        assertEquals("Internal alias map should still contain exactly two entries after original map mutation",
                2, internal.size());
        assertEquals("DateAlias", internal.get("java.util.Date"));
        assertNull("Removed entry must not appear in internal map", internal.get("java.lang.String"));
    }

    /**
     * Retrieves the internal alias map from a ReadOptions instance via reflection.
     * The field name differs between library versions; we try the known possibilities.
     */
    @SuppressWarnings("unchecked")
    private Map<String, String> getInternalAliasMap(ReadOptions readOptions) throws Exception {
        String[] possibleNames = {"typeAliases", "aliasMap", "aliases", "typeAliasMap"};
        for (String name : possibleNames) {
            try {
                var f = ReadOptions.class.getDeclaredField(name);
                f.setAccessible(true);
                Object value = f.get(readOptions);
                if (value instanceof Map) {
                    return (Map<String, String>) value;
                }
            } catch (NoSuchFieldException ignored) {
                // try next name
            }
        }

        // As a last resort, try a public getter if it exists
        try {
            var method = ReadOptions.class.getMethod("getTypeAliases");
            Object value = method.invoke(readOptions);
            if (value instanceof Map) {
                return (Map<String, String>) value;
            }
        } catch (NoSuchMethodException ignored) {
            // ignore
        }

        throw new IllegalStateException("Unable to locate internal alias map field in ReadOptions");
    }
}
