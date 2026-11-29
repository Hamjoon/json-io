package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeNames_17_STest {

    @Test
    public void testAliasTypeNames() {
        // Prepare a map of type aliases
        Map<String, String> originalAliases = new HashMap<>();
        originalAliases.put("java.util.ArrayList", "list");
        originalAliases.put("java.lang.Integer", "int");

        // Build the WriteOptions using the builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.aliasTypeNames(originalAliases);
        WriteOptions options = builder.build();

        // Verify that the aliases are present in the resulting WriteOptions
        Map<String, String> builtAliases = options.getAliasTypeNames();
        assertNotNull("Alias map should not be null", builtAliases);
        assertEquals("list", builtAliases.get("java.util.ArrayList"));
        assertEquals("int", builtAliases.get("java.lang.Integer"));
        assertEquals(2, builtAliases.size());

        // Modify the original map after building to ensure the builder made a defensive copy
        originalAliases.put("java.util.HashMap", "map");
        assertNull("Built options should not reflect changes made to the original map after build",
                builtAliases.get("java.util.HashMap"));
    }
}
