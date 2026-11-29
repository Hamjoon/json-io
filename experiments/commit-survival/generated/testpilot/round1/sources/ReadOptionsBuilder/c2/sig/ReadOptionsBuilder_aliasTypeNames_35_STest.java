package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_35_STest {

    @Test
    public void testAliasTypeNames() {
        // Prepare an alias map
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put("AliasOne", "com.example.ClassOne");
        aliasMap.put("AliasTwo", "com.example.ClassTwo");

        // Build the ReadOptions using the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeNames(aliasMap);
        ReadOptions options = builder.build();

        // Verify that the alias map is stored correctly
        assertNotNull("Alias map should not be null", options.getAliasTypeNames());
        assertEquals("Alias map size should match", aliasMap.size(), options.getAliasTypeNames().size());
        assertEquals("Alias entries should be identical", aliasMap, options.getAliasTypeNames());

        // Verify that the builder made a defensive copy (modifying the original map
        // after building should not affect the options)
        aliasMap.put("AliasThree", "com.example.ClassThree");
        assertFalse("Options should not contain newly added alias",
                options.getAliasTypeNames().containsKey("AliasThree"));
    }
}
