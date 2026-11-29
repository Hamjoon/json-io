package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests the static method {@code WriteOptionsBuilder.removePermanentAliasTypeNamesMatching(String)}.
 * The test adds a permanent alias for a test class, verifies that the alias is present in the
 * internal cache, invokes the removal method with a pattern that matches the class name, and
 * finally checks that the alias entry has been removed.
 */
public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SDTest {

    /** Simple POJO used for the alias test. */
    public static class TestPojo {
        public int value = 42;
    }

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // --------------------------------------------------------------------
        // 1. Register a permanent alias for the test class.
        // --------------------------------------------------------------------
        String className = TestPojo.class.getName();
        String aliasName = "MyAlias";

        // The builder adds the alias to the global (static) cache.
        WriteOptionsBuilder.builder()
                .addPermanentAliasTypeName(className, aliasName)
                .build(); // build to trigger any internal registration

        // --------------------------------------------------------------------
        // 2. Obtain the internal permanent‑alias map via reflection.
        // --------------------------------------------------------------------
        Field mapField = null;
        try {
            // Most recent versions expose a private static field named
            // "permanentAliasTypeNames". If the name changes we fall back to a
            // heuristic search for a Map<String,String> field.
            mapField = WriteOptionsBuilder.class.getDeclaredField("permanentAliasTypeNames");
        } catch (NoSuchFieldException ignored) {
            // Look for any static Map<String,String> field.
            for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType()) && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    mapField = f;
                    break;
                }
            }
        }
        assertNotNull("Could not locate the permanent alias map field via reflection", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);
        assertNotNull("Alias map should not be null", aliasMap);

        // --------------------------------------------------------------------
        // 3. Verify that the alias entry is present before removal.
        // --------------------------------------------------------------------
        assertTrue("Alias map should contain the entry before removal",
                aliasMap.containsKey(className) && aliasMap.get(className).equals(aliasName));

        // --------------------------------------------------------------------
        // 4. Remove the alias using the method under test.
        // --------------------------------------------------------------------
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching(className);

        // --------------------------------------------------------------------
        // 5. Verify that the entry has been removed.
        // --------------------------------------------------------------------
        assertFalse("Alias map should no longer contain the entry after removal",
                aliasMap.containsKey(className));
    }
}
