package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SDUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Obtain the private static permanent‑alias map from MetaUtils via reflection
        Field aliasField = MetaUtils.class.getDeclaredField("PERMANENT_ALIASES");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(null);

        // Preserve original state so the test does not affect other tests / global state
        Map<String, String> original = new HashMap<>(aliasMap);
        try {
            // Arrange – add two permanent aliases, one that matches the pattern and one that does not
            aliasMap.put("com.example.TestClass", "TC");
            aliasMap.put("org.other.OtherClass", "OC");

            assertTrue("Setup failed – alias for com.example.TestClass missing",
                    aliasMap.containsKey("com.example.TestClass"));
            assertTrue("Setup failed – alias for org.other.OtherClass missing",
                    aliasMap.containsKey("org.other.OtherClass"));

            // Act – remove aliases whose class name matches the wildcard pattern
            ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

            // Assert – the matching alias has been removed, the non‑matching alias remains
            assertFalse("Alias for com.example.TestClass should have been removed",
                    aliasMap.containsKey("com.example.TestClass"));
            assertTrue("Alias for org.other.OtherClass should remain",
                    aliasMap.containsKey("org.other.OtherClass"));
        } finally {
            // Restore the original map contents to avoid side‑effects for other tests
            aliasMap.clear();
            aliasMap.putAll(original);
        }
    }
}
