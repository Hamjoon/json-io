package com.cedarsoftware.io;

import org.junit.Test;
import java.util.Map;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SDUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // -----------------------------------------------------------------
        // Obtain the private static permanent alias map from MetaUtils.
        // -----------------------------------------------------------------
        // In json‑io the field is named PERMANENT_ALIAS_MAP (uppercase).
        Field mapField = MetaUtils.class.getDeclaredField("PERMANENT_ALIAS_MAP");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);
        aliasMap.clear();

        // -----------------------------------------------------------------
        // Populate the map with a few entries (using the public helper if it
        // exists, otherwise inserting directly).
        // -----------------------------------------------------------------
        try {
            Method addMethod = MetaUtils.class.getDeclaredMethod(
                    "addPermanentAliasTypeName", String.class, String.class);
            addMethod.setAccessible(true);
            addMethod.invoke(null, "com.mycompany.Foo", "FooAlias");
            addMethod.invoke(null, "com.mycompany.sub.Bar", "BarAlias");
            addMethod.invoke(null, "org.other.Baz", "BazAlias");
        } catch (NoSuchMethodException ignored) {
            // Fallback – directly manipulate the map.
            aliasMap.put("com.mycompany.Foo", "FooAlias");
            aliasMap.put("com.mycompany.sub.Bar", "BarAlias");
            aliasMap.put("org.other.Baz", "BazAlias");
        }

        // Verify the map is populated as expected.
        assertEquals("Setup failed – map should contain three entries", 3, aliasMap.size());
        assertTrue(aliasMap.containsKey("com.mycompany.Foo"));
        assertTrue(aliasMap.containsKey("com.mycompany.sub.Bar"));
        assertTrue(aliasMap.containsKey("org.other.Baz"));

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.mycompany.*");

        // -----------------------------------------------------------------
        // Assert that only the non‑matching entry remains.
        // -----------------------------------------------------------------
        assertEquals("Only the non‑matching entry should remain", 1, aliasMap.size());
        assertFalse("Alias for com.mycompany.Foo should have been removed",
                aliasMap.containsKey("com.mycompany.Foo"));
        assertFalse("Alias for com.mycompany.sub.Bar should have been removed",
                aliasMap.containsKey("com.mycompany.sub.Bar"));
        assertTrue("Alias for org.other.Baz should remain",
                aliasMap.containsKey("org.other.Baz"));
    }
}
