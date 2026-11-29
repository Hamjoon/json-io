package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeNames_14_STest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map with type aliases
        Map<String, String> original = new HashMap<>();
        original.put("java.util.ArrayList", "ListAlias");
        original.put("java.lang.Integer", "IntAlias");

        // Build WriteOptions using the builder
        // The original test used WriteOptionsBuilder.builder() which does not exist.
        // Use the public constructor instead.
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeNames(original);
        Object writeOptions = builder.build(); // concrete type is WriteOptions, but we keep it generic

        // Verify that the alias map stored inside WriteOptions equals the original map
        Field aliasField = writeOptions.getClass().getDeclaredField("aliasTypeNames");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> stored = (Map<String, String>) aliasField.get(writeOptions);
        assertEquals("Alias map should be stored unchanged", original, stored);

        // Verify defensive copy – mutating the original map after building must not affect the stored map
        original.put("java.lang.String", "StrAlias");
        assertFalse("Stored map should not contain newly added entry", stored.containsKey("java.lang.String"));
        assertEquals("Stored map size should remain unchanged", 2, stored.size());
    }
}
