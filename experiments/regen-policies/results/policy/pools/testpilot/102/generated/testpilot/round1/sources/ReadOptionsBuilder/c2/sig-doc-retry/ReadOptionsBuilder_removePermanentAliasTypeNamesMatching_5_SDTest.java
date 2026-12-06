package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_removePermanentAliasTypeNamesMatching_5_SDTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // Locate the internal permanent‑alias map via reflection.
        // The exact field name may change between library versions, so we search
        // for the first static field of type Map<String,String>.
        Field mapField = null;
        for (Field f : MetaUtils.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())
                    && Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the permanent alias map field in MetaUtils", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean state.
        aliasMap.clear();

        // Populate the map with two entries: one that should match the pattern and one that should not.
        aliasMap.put("com.example.Foo", "FooAlias");
        aliasMap.put("org.other.Bar", "BarAlias");

        // Verify initial state.
        assertTrue("Map should contain com.example.Foo before removal", aliasMap.containsKey("com.example.Foo"));
        assertTrue("Map should contain org.other.Bar before removal", aliasMap.containsKey("org.other.Bar"));

        // Invoke the method under test with a pattern that matches only the first entry.
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("com.example.*");

        // The matching entry must be removed.
        assertFalse("com.example.Foo should have been removed", aliasMap.containsKey("com.example.Foo"));
        // The non‑matching entry must remain untouched.
        assertTrue("org.other.Bar should remain", aliasMap.containsKey("org.other.Bar"));
    }
}
