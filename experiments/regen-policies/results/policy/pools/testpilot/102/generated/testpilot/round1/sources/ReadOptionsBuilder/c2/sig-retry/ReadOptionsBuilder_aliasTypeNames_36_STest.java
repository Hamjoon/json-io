package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_36_STest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map with alias → fully‑qualified class name entries
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put("Alias1", "java.lang.String");
        aliasMap.put("Alias2", "java.util.ArrayList");

        // Create the builder and set the alias map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.aliasTypeNames(aliasMap);

        // Verify the builder returns itself for fluent usage
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // Mutate the original map after it has been supplied to the builder
        aliasMap.put("Alias3", "java.lang.Integer");

        // Build the ReadOptions and retrieve the stored alias map via reflection
        ReadOptions options = builder.build();

        // The field name used inside ReadOptions for the alias map is "aliasTypeNames"
        Field aliasField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> storedAliasMap = (Map<String, String>) aliasField.get(options);

        // The stored map must not be null and must contain exactly the entries supplied
        assertNotNull("Stored alias map should not be null", storedAliasMap);
        assertEquals("Stored alias map should contain exactly 2 entries", 2, storedAliasMap.size());
        assertEquals("java.lang.String", storedAliasMap.get("Alias1"));
        assertEquals("java.util.ArrayList", storedAliasMap.get("Alias2"));

        // The builder must have made a defensive copy – changes to the original map must not appear
        assertFalse("Stored alias map must not contain entries added after the call",
                storedAliasMap.containsKey("Alias3"));
    }
}
