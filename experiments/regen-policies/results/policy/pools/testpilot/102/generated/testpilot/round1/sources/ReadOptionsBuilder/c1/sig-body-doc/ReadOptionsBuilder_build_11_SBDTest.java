package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SBDTest {

    @Test
    public void testBuild() throws Exception {
        // Create a builder instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // -----------------------------------------------------------------
        // Use reflection to obtain the private ReadOptions instance that the
        // builder holds.  The test class is in the same package, so we can
        // manipulate its internal state directly.
        // -----------------------------------------------------------------
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        ReadOptions options = (ReadOptions) optionsField.get(builder);

        // Populate a few mutable collections on the options object.
        // These collections will later be wrapped as unmodifiable by build().
        Map<String, Class<?>> aliasMap = new HashMap<>();
        aliasMap.put("MyAlias", String.class);
        options.aliasTypeNames = aliasMap;

        List<FieldFilter> filterList = new ArrayList<>();
        filterList.add(new com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter());
        options.fieldFilters = filterList;

        List<InjectorFactory> injectorList = new ArrayList<>();
        injectorList.add(new MethodInjectorFactory());
        options.injectorFactories = injectorList;

        // -----------------------------------------------------------------
        // Build the ReadOptions instance.
        // -----------------------------------------------------------------
        ReadOptions built = builder.build();

        // -----------------------------------------------------------------
        // Verify that the collections are now unmodifiable.
        // -----------------------------------------------------------------
        // aliasTypeNames should be unmodifiable
        try {
            built.aliasTypeNames.put("Another", Integer.class);
            fail("aliasTypeNames should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // fieldFilters should be unmodifiable
        try {
            built.fieldFilters.add(new com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter());
            fail("fieldFilters should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // injectorFactories should be unmodifiable
        try {
            built.injectorFactories.add(new MethodInjectorFactory());
            fail("injectorFactories should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // -----------------------------------------------------------------
        // Verify that the original mutable collections are still the same
        // objects (i.e., the builder did not replace them before wrapping).
        // -----------------------------------------------------------------
        assertSame(aliasMap, options.aliasTypeNames);
        assertSame(filterList, options.fieldFilters);
        assertSame(injectorList, options.injectorFactories);

        // -----------------------------------------------------------------
        // Verify that caches have been cleared.  The ReadOptions class contains
        // a private field named "classCache" (a Map) that is cleared by build().
        // After building it should be empty.
        // -----------------------------------------------------------------
        Field cacheField = ReadOptions.class.getDeclaredField("classCache");
        cacheField.setAccessible(true);
        Map<?,?> classCache = (Map<?,?>) cacheField.get(built);
        assertTrue("classCache should be empty after build()", classCache.isEmpty());
    }
}
