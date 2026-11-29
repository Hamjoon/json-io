package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_35_SBDTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a mutable map with a single alias entry
        Map<String, String> original = new HashMap<>();
        original.put("java.util.ArrayList", "MyList");

        // Create the builder and apply the alias map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeNames(original);

        // Mutate the original map after the call – the builder must not see this change
        original.put("java.util.HashMap", "MyMap");

        // Build the ReadOptions instance – the alias map is stored inside this object
        ReadOptions options = builder.build();

        // Use reflection to obtain the internal map that the builder (via ReadOptions) stores
        Field field = ReadOptions.class.getDeclaredField("aliasTypeNames");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) field.get(options);

        // Verify that the builder copied the map (size should be 1, not 2)
        assertEquals("Builder should have copied the map, not reference the original", 1, internalMap.size());

        // Verify that the original entry is present and correct
        assertTrue("Alias for ArrayList must be present", internalMap.containsKey("java.util.ArrayList"));
        assertEquals("Alias value must match the one supplied", "MyList", internalMap.get("java.util.ArrayList"));

        // Verify that the later mutation of the original map is not reflected inside the builder
        assertFalse("Builder must not contain the later added alias", internalMap.containsKey("java.util.HashMap"));
    }
}
