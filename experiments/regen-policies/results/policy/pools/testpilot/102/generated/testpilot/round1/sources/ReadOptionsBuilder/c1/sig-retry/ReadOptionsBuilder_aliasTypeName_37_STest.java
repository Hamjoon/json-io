package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_STest {

    // Simple class used for aliasing
    private static class Dummy {}

    @Test
    public void testAliasTypeName() {
        // Build a ReadOptions instance with an alias for Dummy
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeName(Dummy.class, "myDummy");
        ReadOptions options = builder.build();

        // Obtain the alias map via the public accessor (no reflection needed)
        Map<String, Class<?>> aliasMap = options.getTypeAliases();

        // Verify that the alias map contains the expected entry
        assertNotNull("Alias map should not be null", aliasMap);
        assertTrue("Alias map should contain the alias key", aliasMap.containsKey("myDummy"));
        assertEquals("Alias should map to the Dummy class", Dummy.class, aliasMap.get("myDummy"));
    }
}
