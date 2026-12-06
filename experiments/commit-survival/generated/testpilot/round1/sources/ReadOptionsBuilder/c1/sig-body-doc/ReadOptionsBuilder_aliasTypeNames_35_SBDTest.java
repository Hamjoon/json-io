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

        // Access the private field that stores the aliases (defensive copy is expected)
        Field field = ReadOptionsBuilder.class.getDeclaredField("typeAliases");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internal = (Map<String, String>) field.get(builder);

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
