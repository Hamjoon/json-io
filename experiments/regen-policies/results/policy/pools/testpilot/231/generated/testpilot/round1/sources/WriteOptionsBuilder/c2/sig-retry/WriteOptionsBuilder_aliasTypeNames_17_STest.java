package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeNames_17_STest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map of type‑name aliases
        Map<String, String> original = new HashMap<>();
        original.put("java.util.ArrayList", "list");
        original.put("java.util.HashMap", "map");

        // Build WriteOptions using the aliasTypeNames method.
        // WriteOptionsBuilder does not provide a static builder() method,
        // so we instantiate it directly.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.aliasTypeNames(original);
        Object writeOptions = builder.build();   // the concrete type is WriteOptions

        // Use reflection to obtain the internal alias map from the built options
        Field aliasField = writeOptions.getClass().getDeclaredField("aliasTypeNames");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> builtAliases = (Map<String, String>) aliasField.get(writeOptions);

        // The built map must contain exactly the entries we supplied
        assertEquals("Alias map should match the one supplied to the builder", original, builtAliases);

        // Verify that the builder made a defensive copy – mutating the original map
        // after building must not affect the stored aliases.
        original.put("java.lang.String", "str");
        assertFalse("Built alias map must be immutable with respect to the original map",
                builtAliases.containsKey("java.lang.String"));
    }
}
