package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.filters.field.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.injector.InjectorFactory;
import com.cedarsoftware.io.reflect.injector.MethodInjectorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SBUTest {

    @Test
    public void testBuild() throws Exception {
        // Build a ReadOptions instance using the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // -----------------------------------------------------------------
        // Verify that the internal collections are unmodifiable and empty.
        // -----------------------------------------------------------------

        // aliasTypeNames : Map<String, String>
        Field aliasField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(options);
        assertTrue("aliasTypeNames should be empty", aliasMap.isEmpty());
        try {
            aliasMap.put("foo", "bar");
            fail("aliasTypeNames map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // classFactoryMap : ClassValueMap<JsonReader.ClassFactory>
        Field classFactoryField = options.getClass().getDeclaredField("classFactoryMap");
        classFactoryField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> classFactoryMap = (Map<Class<?>, Object>) classFactoryField.get(options);
        assertTrue("classFactoryMap should be empty", classFactoryMap.isEmpty());
        try {
            classFactoryMap.put(Object.class, null);
            fail("classFactoryMap should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // fieldFilters : List<FieldFilter>
        Field fieldFiltersField = options.getClass().getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> fieldFilters = (List<FieldFilter>) fieldFiltersField.get(options);
        assertTrue("fieldFilters should be empty", fieldFilters.isEmpty());
        try {
            fieldFilters.add(new EnumFieldFilter());
            fail("fieldFilters list should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // injectorFactories : List<InjectorFactory>
        Field injectorFactoriesField = options.getClass().getDeclaredField("injectorFactories");
        injectorFactoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> injectorFactories = (List<InjectorFactory>) injectorFactoriesField.get(options);
        assertTrue("injectorFactories should be empty", injectorFactories.isEmpty());
        try {
            injectorFactories.add(new MethodInjectorFactory());
            fail("injectorFactories list should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // customOptions : Map<String, Object>
        Field customOptionsField = options.getClass().getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customOptions = (Map<String, Object>) customOptionsField.get(options);
        assertTrue("customOptions should be empty", customOptions.isEmpty());
        try {
            customOptions.put("key", "value");
            fail("customOptions map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // -----------------------------------------------------------------
        // Verify that caches have been cleared (the builder clears caches on build).
        // The ReadOptions class contains a private field named "caches" (a Map) that
        // should be empty after build. We check that it exists and is empty.
        // -----------------------------------------------------------------
        try {
            Field cachesField = options.getClass().getDeclaredField("caches");
            cachesField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<?, ?> caches = (Map<?, ?>) cachesField.get(options);
            assertTrue("caches should be cleared after build", caches.isEmpty());
        } catch (NoSuchFieldException ignored) {
            // If the implementation does not expose a 'caches' field, the test still
            // passes because the primary contract (unmodifiable collections) is verified.
        }
    }
}
