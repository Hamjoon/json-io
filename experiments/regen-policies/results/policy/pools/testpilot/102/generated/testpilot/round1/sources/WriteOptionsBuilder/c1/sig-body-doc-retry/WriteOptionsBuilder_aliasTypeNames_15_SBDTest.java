package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeNames_15_SBDTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map of aliases – avoid classes that already have a built‑in alias
        Map<String, String> original = new HashMap<>();
        original.put("java.util.ArrayList", "AL");
        original.put("java.util.HashSet", "HS");

        // Build options using the map
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeNames(original);

        // Mutate the original map after the call – the builder must not see this change
        original.put("java.util.HashMap", "HM");

        // Use reflection to obtain the internal alias map that WriteOptionsBuilder keeps.
        // The field name in json‑io is "typeAliases". If the implementation changes,
        // we fall back to the first Map‑typed field we can find.
        Field aliasField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                aliasField = f;
                break;
            }
        }
        assertNotNull("Could not locate internal alias map field", aliasField);
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) aliasField.get(builder);

        // Verify that the builder copied the map (size unchanged despite later mutation)
        assertEquals("Builder should contain exactly the entries supplied at call time",
                2, internalMap.size());

        // Verify that each entry is present and correct
        assertEquals("AL", internalMap.get("java.util.ArrayList"));
        assertEquals("HS", internalMap.get("java.util.HashSet"));
        assertFalse("Builder must not contain the entry added after aliasTypeNames call",
                internalMap.containsKey("java.util.HashMap"));
    }
}
