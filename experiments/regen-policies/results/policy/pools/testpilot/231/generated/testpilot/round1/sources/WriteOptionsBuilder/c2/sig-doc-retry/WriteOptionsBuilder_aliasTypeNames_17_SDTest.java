package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeNames_17_SDTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map with a single alias entry
        Map<String, String> original = new HashMap<>();
        original.put("java.util.ArrayList", "AL");

        // Create the builder and invoke aliasTypeNames
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.aliasTypeNames(original);

        // Verify that the method returns the same builder instance (fluent API)
        assertSame("aliasTypeNames should return the same builder for chaining", builder, returned);

        // Modify the original map after the call – this must NOT affect the builder's internal state
        original.put("java.util.HashMap", "HM");

        // Build the WriteOptions
        WriteOptions options = builder.build();

        // Retrieve the internal alias map via reflection (WriteOptions does not expose a public getter)
        Field aliasMapField = WriteOptions.class.getDeclaredField("aliasMap");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // The alias map inside WriteOptions must be a copy of the map supplied at the time of the call
        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias map should contain exactly one entry", 1, aliasMap.size());
        assertEquals("Alias for java.util.ArrayList should be 'AL'",
                "AL", aliasMap.get("java.util.ArrayList"));
        assertNull("Alias for java.util.HashMap should not be present", aliasMap.get("java.util.HashMap"));

        // Ensure the internal map is not the same instance as the original map
        assertNotSame("Internal alias map must be a copy, not the original reference",
                original, aliasMap);
    }
}
