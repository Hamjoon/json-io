package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_STest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – add a permanent alias that we can later remove
        // -----------------------------------------------------------------
        final String testClassName = "com.cedarsoftware.io.TestAliasTarget";
        final String testAlias = "TestAlias";

        // Ensure a clean state before we start
        clearPermanentAliasMap();

        // Add the alias using the public API
        WriteOptionsBuilder.addPermanentAliasTypeName(testClassName, testAlias);

        // Verify that the alias was added (via reflection on the internal map)
        Map<String, String> aliasMap = getPermanentAliasMap();
        assertTrue("Alias map should contain the test class name after addition",
                aliasMap.containsKey(testClassName));
        assertEquals("Alias value should match what was added",
                testAlias, aliasMap.get(testClassName));

        // -----------------------------------------------------------------
        // Act – remove aliases that match the pattern
        // -----------------------------------------------------------------
        // The pattern matches the fully‑qualified name we just added
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com\\.cedarsoftware\\.io\\..*");

        // -----------------------------------------------------------------
        // Assert – the map no longer contains the entry
        // -----------------------------------------------------------------
        aliasMap = getPermanentAliasMap(); // re‑fetch in case the map was replaced
        assertFalse("Alias map should no longer contain the test class name after removal",
                aliasMap.containsKey(testClassName));

        // Clean up – restore original state for any other tests
        clearPermanentAliasMap();
    }

    // -----------------------------------------------------------------
    // Helper methods to interact with the private static map inside WriteOptionsBuilder
    // -----------------------------------------------------------------
    @SuppressWarnings("unchecked")
    private static Map<String, String> getPermanentAliasMap() throws Exception {
        Field field = WriteOptionsBuilder.class.getDeclaredField("permanentAliasTypeNames");
        field.setAccessible(true);
        return (Map<String, String>) field.get(null);
    }

    private static void clearPermanentAliasMap() throws Exception {
        Map<String, String> map = getPermanentAliasMap();
        map.clear();
    }
}
