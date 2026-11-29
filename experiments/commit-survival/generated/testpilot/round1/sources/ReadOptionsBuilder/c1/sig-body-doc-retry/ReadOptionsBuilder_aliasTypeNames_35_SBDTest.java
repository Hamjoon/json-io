package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_35_SBDTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map of class name -> alias
        Map<String, String> original = new HashMap<>();
        original.put("java.util.ArrayList", "listAlias");
        original.put("java.util.HashMap", "mapAlias");

        // Build options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeNames(original);

        // -----------------------------------------------------------------
        // Locate the internal Map that stores the aliases.
        // The field name may change between library versions, so we look
        // for a Map field whose name contains the word "alias" (case‑insensitive).
        // If such a field cannot be found we fall back to the first Map field.
        // -----------------------------------------------------------------
        Field aliasField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                if (f.getName().toLowerCase().contains("alias")) {
                    aliasField = f;
                    break;
                }
                // remember a generic Map field in case a more specific one is not present
                if (aliasField == null) {
                    aliasField = f;
                }
            }
        }
        assertNotNull("ReadOptionsBuilder should contain a Map field for type aliases", aliasField);
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internal = (Map<String, String>) aliasField.get(builder);

        // Verify that the internal map contains exactly the entries we supplied
        assertEquals("Internal alias map should have same size as original", original.size(), internal.size());
        assertTrue("Internal map should contain entry for ArrayList", internal.containsKey("java.util.ArrayList"));
        assertEquals("Alias for ArrayList should match", "listAlias", internal.get("java.util.ArrayList"));
        assertTrue("Internal map should contain entry for HashMap", internal.containsKey("java.util.HashMap"));
        assertEquals("Alias for HashMap should match", "mapAlias", internal.get("java.util.HashMap"));

        // Modify the original map after the call and ensure the builder's map is unchanged (defensive copy)
        original.put("java.lang.String", "stringAlias");
        assertFalse("Builder's internal map should not be affected by later changes to the original map",
                internal.containsKey("java.lang.String"));
        assertEquals("Builder's internal map size should remain unchanged after original map mutation",
                2, internal.size());
    }
}
