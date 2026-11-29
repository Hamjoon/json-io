package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_STest {

    /** Simple dummy class used for alias registration */
    private static class Dummy {}

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange – create a builder and register an alias for Dummy.class
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeName(Dummy.class, "dummyAlias");

        // Act – build the ReadOptions instance
        ReadOptions options = builder.build();

        // -----------------------------------------------------------------
        // The internal alias map is not guaranteed to be exposed via a
        // public field named "typeAliases".  Different versions of json‑io
        // may store the map under a different field name or expose it
        // through a getter.  The test therefore discovers the map
        // reflectively in a version‑agnostic way:
        //   1. Look for a public getter called getTypeAliases().
        //   2. If not found, scan all declared fields for a Map<String,Class<?>>
        //      and use the first one that matches.
        // -----------------------------------------------------------------
        Map<String, Class<?>> aliasMap = null;

        // 1. Try a public getter first
        try {
            Method getter = ReadOptions.class.getMethod("getTypeAliases");
            @SuppressWarnings("unchecked")
            Map<String, Class<?>> map = (Map<String, Class<?>>) getter.invoke(options);
            aliasMap = map;
        } catch (NoSuchMethodException ignored) {
            // No public getter – fall back to field inspection
        }

        // 2. If still null, search declared fields
        if (aliasMap == null) {
            for (Field f : ReadOptions.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    Map<String, Class<?>> map = (Map<String, Class<?>>) f.get(options);
                    // Heuristic: the map should contain at least the alias we just added
                    if (map != null && map.containsKey("dummyAlias")) {
                        aliasMap = map;
                        break;
                    }
                }
            }
        }

        // -----------------------------------------------------------------
        // Now perform the assertions on the discovered map.
        // -----------------------------------------------------------------
        assertNotNull("Alias map should not be null", aliasMap);
        assertTrue("Alias map should contain the registered alias",
                aliasMap.containsKey("dummyAlias"));
        assertEquals("Alias should map to the correct class",
                Dummy.class, aliasMap.get("dummyAlias"));
    }
}
