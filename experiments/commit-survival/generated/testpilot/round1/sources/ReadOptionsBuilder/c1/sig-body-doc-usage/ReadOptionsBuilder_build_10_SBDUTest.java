package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_10_SBDUTest {

    @Test
    public void testBuild() throws Exception {
        // Create a builder instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // -----------------------------------------------------------------
        // Use reflection to inject mutable collections into the builder's
        // internal ReadOptions instance before calling build().
        // -----------------------------------------------------------------
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        ReadOptions internalOptions = (ReadOptions) optionsField.get(builder);

        // aliasTypeNames – mutable map with one entry
        Map<String, Class<?>> aliasMap = new HashMap<>();
        aliasMap.put("myAlias", String.class);
        setField(internalOptions, "aliasTypeNames", aliasMap);

        // notCustomReadClasses – mutable set with one entry
        Set<Class<?>> notCustomSet = new HashSet<>();
        notCustomSet.add(Integer.class);
        setField(internalOptions, "notCustomReadClasses", notCustomSet);

        // fieldFilters – mutable list with one filter
        List<com.cedarsoftware.io.reflect.filters.FieldFilter> filterList = new ArrayList<>();
        filterList.add(new StaticFieldFilter());
        setField(internalOptions, "fieldFilters", filterList);

        // -----------------------------------------------------------------
        // Build the ReadOptions object
        // -----------------------------------------------------------------
        ReadOptions readOptions = builder.build();

        // -----------------------------------------------------------------
        // Verify that the data we injected is present
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> builtAliasMap = (Map<String, Class<?>>) getField(readOptions, "aliasTypeNames");
        assertEquals("myAlias", builtAliasMap.keySet().iterator().next());
        assertEquals(String.class, builtAliasMap.get("myAlias"));

        @SuppressWarnings("unchecked")
        Set<Class<?>> builtNotCustomSet = (Set<Class<?>>) getField(readOptions, "notCustomReadClasses");
        assertTrue(builtNotCustomSet.contains(Integer.class));

        @SuppressWarnings("unchecked")
        List<com.cedarsoftware.io.reflect.filters.FieldFilter> builtFilterList =
                (List<com.cedarsoftware.io.reflect.filters.FieldFilter>) getField(readOptions, "fieldFilters");
        assertEquals(1, builtFilterList.size());
        assertTrue(builtFilterList.get(0) instanceof StaticFieldFilter);

        // -----------------------------------------------------------------
        // Verify that the collections are now unmodifiable
        // -----------------------------------------------------------------
        // aliasTypeNames
        try {
            builtAliasMap.put("newAlias", Integer.class);
            fail("aliasTypeNames should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // notCustomReadClasses
        try {
            builtNotCustomSet.add(Long.class);
            fail("notCustomReadClasses should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // fieldFilters
        try {
            builtFilterList.add(new StaticFieldFilter());
            fail("fieldFilters should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    // -----------------------------------------------------------------
    // Helper methods for reflective field access
    // -----------------------------------------------------------------
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }
}
