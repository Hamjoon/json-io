package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.injector.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SBDTest {

    @Test
    public void testBuild() throws Exception {
        // -----------------------------------------------------------------
        // Build a ReadOptions instance using the public builder API.
        // -----------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // add a single alias
        builder.withAlias("MyAlias", String.class);

        // add a field filter
        builder.withFieldFilter(new StaticFieldFilter());

        // add an injector factory
        InjectorFactory injectorFactory = new MethodInjectorFactory();
        builder.withInjectorFactory(injectorFactory);

        // -----------------------------------------------------------------
        // Build the immutable ReadOptions instance.
        // -----------------------------------------------------------------
        ReadOptions built = builder.build();

        // -----------------------------------------------------------------
        // Use reflection to obtain the internal collections that the
        // builder wrapped as unmodifiable.
        // -----------------------------------------------------------------
        Field aliasField = ReadOptions.class.getDeclaredField("aliasTypeNames");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) aliasField.get(built);

        Field filtersField = ReadOptions.class.getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filterList = (List<FieldFilter>) filtersField.get(built);

        Field injectorsField = ReadOptions.class.getDeclaredField("injectorFactories");
        injectorsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> injectorList = (List<InjectorFactory>) injectorsField.get(built);

        // -----------------------------------------------------------------
        // Verify that the collections contain the values we added.
        // -----------------------------------------------------------------
        assertTrue(aliasMap.containsKey("MyAlias"));
        assertEquals(String.class, aliasMap.get("MyAlias"));

        assertEquals(1, filterList.size());
        assertTrue(filterList.get(0) instanceof StaticFieldFilter);

        assertEquals(1, injectorList.size());
        assertTrue(injectorList.get(0) instanceof MethodInjectorFactory);

        // -----------------------------------------------------------------
        // Verify that the collections are now unmodifiable.
        // -----------------------------------------------------------------
        try {
            aliasMap.put("Another", Integer.class);
            fail("aliasTypeNames should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            filterList.add(new EnumFieldFilter());
            fail("fieldFilters should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            injectorList.add(new MethodInjectorFactory());
            fail("injectorFactories should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // -----------------------------------------------------------------
        // Verify that the internal class cache has been cleared.
        // -----------------------------------------------------------------
        Field cacheField = ReadOptions.class.getDeclaredField("classCache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<?, ?> classCache = (Map<?, ?>) cacheField.get(built);
        assertTrue("classCache should be empty after build()", classCache.isEmpty());
    }
}
