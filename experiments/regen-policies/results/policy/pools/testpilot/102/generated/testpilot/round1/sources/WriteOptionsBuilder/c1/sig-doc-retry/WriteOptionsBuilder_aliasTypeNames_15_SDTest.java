package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeNames_15_SDTest {

    @Test
    public void testAliasTypeNames() {
        // Prepare a mutable map with a single alias
        Map<String, String> original = new HashMap<>();
        original.put("java.util.Date", "MyDate");

        // Create a fresh builder and apply the alias map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.aliasTypeNames(original);

        // The method should return the same builder instance for chaining
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // Build the WriteOptions to inspect the internal state
        WriteOptions options = builder.build();

        // The options should contain a copy of the map, not the original reference.
        // Since WriteOptions does not expose a public getter for the alias map,
        // we obtain it via reflection.
        Map<String, String> internal = null;
        try {
            Field f = WriteOptions.class.getDeclaredField("aliasTypeNames");
            f.setAccessible(true);
            //noinspection unchecked
            internal = (Map<String, String>) f.get(options);
        } catch (Exception e) {
            fail("Unable to access internal alias map via reflection: " + e);
        }

        assertNotNull("Internal alias map must not be null", internal);
        assertNotSame("Internal alias map must be a copy, not the original instance", original, internal);

        // The internal map must contain the entry we supplied
        assertEquals("Alias for java.util.Date must be present", "MyDate", internal.get("java.util.Date"));
        assertEquals("Internal map must contain exactly one entry", 1, internal.size());

        // Mutate the original map after the builder call
        original.put("java.lang.Integer", "MyInt");

        // The internal map must remain unchanged, proving a defensive copy was made
        assertNull("Internal map must not contain newly added alias from original map",
                internal.get("java.lang.Integer"));
        assertEquals("Internal map size must still be one after original map mutation", 1, internal.size());
    }
}
