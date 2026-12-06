package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_36_SBTest {

    @Test
    public void testAliasTypeNames() {
        // Prepare a map of alias -> fully‑qualified class name
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put("myAlias", "com.example.MyClass");
        aliasMap.put("yourAlias", "com.example.YourClass");

        // Apply the alias map to the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeNames(aliasMap);

        // Build the ReadOptions and retrieve the stored alias map
        ReadOptions options = builder.build();
        Map<String, String> result = options.getAliasTypeNames();

        // Verify that the alias map was correctly transferred
        assertNotNull("Alias map should not be null", result);
        assertEquals("Alias map should contain exactly 2 entries", 2, result.size());
        assertEquals("com.example.MyClass", result.get("myAlias"));
        assertEquals("com.example.YourClass", result.get("yourAlias"));
    }
}
