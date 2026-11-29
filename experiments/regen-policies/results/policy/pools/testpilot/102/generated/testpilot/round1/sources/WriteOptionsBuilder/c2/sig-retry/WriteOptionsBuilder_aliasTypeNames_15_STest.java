package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeNames_15_STest {

    @Test
    public void testAliasTypeNames() {
        // Prepare a map of type‑name aliases using real classes that are guaranteed to exist.
        Map<String, String> aliases = new HashMap<>();
        aliases.put("java.util.ArrayList", "ListAlias");
        aliases.put("java.util.HashMap", "MapAlias");

        // Create a builder and set the alias map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.aliasTypeNames(aliases);

        // The method must return the same builder to allow chaining
        assertSame("aliasTypeNames should return the same builder for chaining", builder, returned);

        // Build the WriteOptions instance
        WriteOptions options = builder.build();

        // Verify that the alias map stored inside WriteOptions matches the supplied map.
        // WriteOptions does not expose a public getter, so we use reflection.
        try {
            java.lang.reflect.Field field = WriteOptions.class.getDeclaredField("aliasTypeNames");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> stored = (Map<String, String>) field.get(options);
            assertEquals("The stored alias map should be equal to the supplied map", aliases, stored);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access aliasTypeNames field via reflection: " + e);
        }

        // Ensure the builder made a defensive copy – changes to the original map must not affect the built options.
        aliases.put("java.lang.String", "StringAlias");
        try {
            java.lang.reflect.Field field = WriteOptions.class.getDeclaredField("aliasTypeNames");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> storedAfter = (Map<String, String>) field.get(options);
            assertFalse("Builder should copy the map; modifications after build must not be reflected",
                    storedAfter.containsKey("java.lang.String"));
        } catch (Exception e) {
            fail("Reflection error while checking defensive copy: " + e);
        }
    }
}
