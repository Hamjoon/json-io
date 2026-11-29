package com.cedarsoftware.io;

import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

/**
 * Test for {@link ReadOptionsBuilder#removePermanentAliasTypeNamesMatching(String)}.
 *
 * The original test failed because the internal permanent‑alias map is declared in
 * {@link ReadOptionsBuilder}, not in {@link MetaUtils}. This version reflects the correct
 * class, accesses the map, adds a test entry, invokes the removal method with a matching
 * pattern and finally verifies that the entry has been removed.
 */
public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SDUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // ----------------------------------------------------------------------
        // 1. Obtain the internal permanent‑alias map via reflection.
        // ----------------------------------------------------------------------
        java.lang.reflect.Field mapField = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_ALIAS_MAP");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // ----------------------------------------------------------------------
        // 2. Insert a test entry (class name → alias) into the map.
        // ----------------------------------------------------------------------
        String testClassName = DummyClass.class.getName();
        String testAlias = "DummyAlias";
        aliasMap.put(testClassName, testAlias);

        // Ensure the entry is really there before we invoke the method under test.
        assertTrue("Test alias must be present before removal", aliasMap.containsKey(testClassName));
        assertEquals("Alias value must match what we inserted", testAlias, aliasMap.get(testClassName));

        // ----------------------------------------------------------------------
        // 3. Call the method under test with a pattern that matches the class name.
        //    The pattern language uses '*' for any sequence and '?' for a single character.
        // ----------------------------------------------------------------------
        // The pattern "com.cedarsoftware.io.*DummyClass" will match the fully‑qualified name.
        String pattern = "com.cedarsoftware.io.*DummyClass";
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching(pattern);

        // ----------------------------------------------------------------------
        // 4. Verify that the entry has been removed.
        // ----------------------------------------------------------------------
        assertFalse("Test alias must have been removed by the pattern", aliasMap.containsKey(testClassName));

        // ----------------------------------------------------------------------
        // 5. Clean‑up: make sure the map is left in a pristine state for other tests.
        // ----------------------------------------------------------------------
        aliasMap.remove(testClassName);
    }

    // ----------------------------------------------------------------------
    // Dummy class used solely for the purpose of the test.
    // ----------------------------------------------------------------------
    private static class DummyClass {
        // No content needed.
    }
}
