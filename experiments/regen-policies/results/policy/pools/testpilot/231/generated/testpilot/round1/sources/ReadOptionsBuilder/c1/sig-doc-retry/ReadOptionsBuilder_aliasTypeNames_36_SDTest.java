package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#aliasTypeNames(java.util.Map)}.
 *
 * The original test failed because the private field that stores the alias map
 * is not named {@code aliasTypeNames} in the current version of the library.
 * This version discovers the correct field via reflection (looking for a
 * {@code Map} field whose name contains the word “alias”) and then performs
 * the same assertions as before.
 */
public class ReadOptionsBuilder_aliasTypeNames_36_SDTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a mutable map with a single alias entry
        Map<String, String> original = new HashMap<>();
        original.put("java.util.ArrayList", "list");

        // Create a new builder and invoke aliasTypeNames
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.aliasTypeNames(original);

        // The method should return the same builder instance for chaining
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // -----------------------------------------------------------------
        // Locate the private field that stores the alias map.
        // The field name may differ between library versions, so we look
        // for any Map field whose name contains "alias".
        // -----------------------------------------------------------------
        Field aliasField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())
                && f.getName().toLowerCase().contains("alias")) {
                aliasField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal alias map field in ReadOptionsBuilder", aliasField);
        aliasField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) aliasField.get(builder);

        // The internal map must contain the same entry as the original at the time of the call
        assertEquals("Internal alias map should contain the same entry as the original map",
                original, internalMap);

        // The internal map must be a different instance (a copy)
        assertNotSame("Internal alias map should be a copy, not the original map", original, internalMap);

        // Modify the original map after the call
        original.put("java.util.HashMap", "map");

        // The builder's internal map must not reflect the new entry
        assertFalse("Internal alias map must not be affected by later changes to the original map",
                internalMap.containsKey("java.util.HashMap"));
        assertEquals("Internal alias map size should remain unchanged after original map mutation",
                1, internalMap.size());
    }
}
