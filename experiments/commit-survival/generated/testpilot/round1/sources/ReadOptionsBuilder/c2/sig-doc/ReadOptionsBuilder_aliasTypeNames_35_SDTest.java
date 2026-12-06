package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_35_SDTest {

    @Test
    public void testAliasTypeNames() {
        // Arrange: create a mutable map with a single alias entry
        Map<String, String> original = new HashMap<>();
        original.put("java.util.ArrayList", "MyList");

        // Act: configure the builder with the map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.aliasTypeNames(original);

        // Assert: the builder returns itself for chaining
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // Mutate the original map after it has been passed to the builder
        original.put("java.util.HashMap", "MyMap");

        // Build the ReadOptions and retrieve the internal alias map
        ReadOptions options = builder.build();
        Map<String, String> aliasMap = options.getAliasTypeNames();

        // Verify that the builder made a defensive copy – the new entry must NOT be present
        assertEquals("Alias map should contain exactly one entry", 1, aliasMap.size());
        assertTrue("Alias map should contain the original entry",
                aliasMap.containsKey("java.util.ArrayList") &&
                "MyList".equals(aliasMap.get("java.util.ArrayList")));

        // Verify that the unexpected entry is absent
        assertFalse("Alias map should not contain the entry added after configuration",
                aliasMap.containsKey("java.util.HashMap"));
    }
}
