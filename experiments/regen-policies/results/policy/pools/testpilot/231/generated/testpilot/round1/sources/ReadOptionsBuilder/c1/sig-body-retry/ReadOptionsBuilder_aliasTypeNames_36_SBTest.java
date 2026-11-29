package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_36_SBTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map of aliases to be added
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put("A", "com.example.A");
        aliasMap.put("B", "com.example.B");
        aliasMap.put("C", "com.example.C");

        // Create a new builder and invoke aliasTypeNames
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeNames(aliasMap);

        // Build the ReadOptions instance that actually holds the map
        ReadOptions readOptions = builder.build();

        // Use reflection to obtain the private field that stores the aliases
        Field field = ReadOptions.class.getDeclaredField("aliasTypeNames");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) field.get(readOptions);

        // Verify that the internal map contains exactly the entries we supplied
        assertNotNull("Internal alias map should not be null", internalMap);
        assertEquals("Internal alias map should have the same size as the supplied map",
                aliasMap.size(), internalMap.size());
        assertTrue("Internal alias map should contain all supplied keys",
                internalMap.keySet().containsAll(aliasMap.keySet()));
        for (Map.Entry<String, String> e : aliasMap.entrySet()) {
            assertEquals("Alias for key '" + e.getKey() + "' should match",
                    e.getValue(), internalMap.get(e.getKey()));
        }
    }
}
