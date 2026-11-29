package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_35_STest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map with a single alias entry
        Map<String, String> originalMap = new HashMap<>();
        originalMap.put("java.util.ArrayList", "my.ArrayListAlias");

        // Build the ReadOptions using the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeNames(originalMap);
        ReadOptions options = builder.build();

        // Use reflection to obtain the private field that stores the alias map
        Field aliasField = ReadOptions.class.getDeclaredField("aliasTypeNames");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> storedMap = (Map<String, String>) aliasField.get(options);

        // Verify that the stored map contains the expected entry
        assertNotNull("Alias map should not be null", storedMap);
        assertEquals("Alias map should contain exactly one entry", 1, storedMap.size());
        assertEquals("Alias value should match the one supplied",
                "my.ArrayListAlias", storedMap.get("java.util.ArrayList"));

        // Verify that the builder made a defensive copy: mutating the original map
        // after building must not affect the stored map.
        originalMap.put("java.util.HashMap", "my.HashMapAlias");
        assertNull("Stored map should not contain newly added key from original map",
                storedMap.get("java.util.HashMap"));
        assertEquals("Stored map should still contain only the original entry",
                1, storedMap.size());
    }
}
