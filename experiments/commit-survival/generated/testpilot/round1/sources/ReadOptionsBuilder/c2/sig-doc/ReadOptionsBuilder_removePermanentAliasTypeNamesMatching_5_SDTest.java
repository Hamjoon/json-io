package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SDTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() {
        // Obtain the internal permanent‑alias map and start from a clean state
        Map<String, String> aliasMap = ReadOptionsBuilder.getPermanentAliasTypeNames();
        aliasMap.clear();

        // 1. Add a known permanent alias
        ReadOptionsBuilder.addPermanentAliasTypeName("com.cedarsoftware.io.TestClassA", "TCA");
        assertTrue("Alias map should contain the added entry", aliasMap.containsKey("com.cedarsoftware.io.TestClassA"));
        assertEquals("Alias value should be stored correctly", "TCA", aliasMap.get("com.cedarsoftware.io.TestClassA"));

        // 2. Remove it using a wildcard pattern that matches the fully‑qualified class name
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.cedarsoftware.io.*");
        assertFalse("Alias map should no longer contain the entry after removal", aliasMap.containsKey("com.cedarsoftware.io.TestClassA"));

        // 3. Add a second entry that should *not* be removed by the next pattern
        ReadOptionsBuilder.addPermanentAliasTypeName("org.example.OtherClass", "OC");
        assertTrue("Second entry must be present before the non‑matching removal", aliasMap.containsKey("org.example.OtherClass"));

        // 4. Use a pattern that does not match the second entry
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.cedarsoftware.io.?est*");
        assertTrue("Non‑matching entry must remain untouched", aliasMap.containsKey("org.example.OtherClass"));

        // Clean up for any other tests that might run in the same JVM
        aliasMap.clear();
    }
}
