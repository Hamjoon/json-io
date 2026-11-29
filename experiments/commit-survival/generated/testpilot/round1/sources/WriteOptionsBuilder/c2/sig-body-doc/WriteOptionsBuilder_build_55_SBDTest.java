package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_55_SBDTest {

    @Test
    public void testBuild() throws Exception {
        // ------------------------------------------------------------
        // 1. Create a builder and inject mutable collections into its
        //    internal WriteOptions instance via reflection.
        // ------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Access the private 'options' field inside the builder.
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        Class<?> optClass = options.getClass();

        // Helper to set a field value via reflection.
        java.util.function.BiConsumer<String, Object> setOption = (name, value) -> {
            try {
                Field f = optClass.getDeclaredField(name);
                f.setAccessible(true);
                f.set(options, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // Populate a few mutable collections with test data.
        Map<String, String> incFields = new HashMap<>();
        incFields.put("testField", "alias");
        setOption.accept("includedFieldNames", incFields);

        Set<Class<?>> notCustom = new HashSet<>();
        notCustom.add(String.class);
        setOption.accept("notCustomWrittenClasses", notCustom);

        Map<Class<?>, FieldFilter> fieldFilt = new HashMap<>();
        fieldFilt.put(Object.class, new EnumFieldFilter());
        setOption.accept("fieldFilters", fieldFilt);

        Map<Class<?>, MethodFilter> methodFilt = new HashMap<>();
        methodFilt.put(Object.class, new DefaultMethodFilter());
        setOption.accept("methodFilters", methodFilt);

        Map<Class<?>, AccessorFactory> accessorFact = new HashMap<>();
        accessorFact.put(Object.class, new GetMethodAccessorFactory());
        setOption.accept("accessorFactories", accessorFact);

        // ------------------------------------------------------------
        // 2. Build the WriteOptions instance.
        // ------------------------------------------------------------
        Object built = builder.build();

        // The builder should return the same WriteOptions instance it held.
        assertSame("build() must return the same WriteOptions instance", options, built);

        // ------------------------------------------------------------
        // 3. Verify that all collections have been wrapped as unmodifiable.
        // ------------------------------------------------------------
        // Helper to fetch a field value.
        java.util.function.Function<String, Object> getOption = name -> {
            try {
                Field f = optClass.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(built);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // Map – includedFieldNames
        @SuppressWarnings("unchecked")
        Map<String, String> incMap = (Map<String, String>) getOption.apply("includedFieldNames");
        assertTrue("includedFieldNames should be unmodifiable", Collections.unmodifiableMap(new HashMap<>()).getClass()
                .isInstance(incMap));
        try {
            incMap.put("another", "value");
            fail("expected UnsupportedOperationException when modifying includedFieldNames");
        } catch (UnsupportedOperationException ignored) {
        }

        // Set – notCustomWrittenClasses
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) getOption.apply("notCustomWrittenClasses");
        assertTrue("notCustomWrittenClasses should be unmodifiable", Collections.unmodifiableSet(new HashSet<>()).getClass()
                .isInstance(notCustomSet));
        try {
            notCustomSet.add(Integer.class);
            fail("expected UnsupportedOperationException when modifying notCustomWrittenClasses");
        } catch (UnsupportedOperationException ignored) {
        }

        // Map – fieldFilters
        @SuppressWarnings("unchecked")
        Map<Class<?>, FieldFilter> ffMap = (Map<Class<?>, FieldFilter>) getOption.apply("fieldFilters");
        assertTrue("fieldFilters should be unmodifiable", Collections.unmodifiableMap(new HashMap<>()).getClass()
                .isInstance(ffMap));
        try {
            ffMap.put(String.class, new StaticFieldFilter());
            fail("expected UnsupportedOperationException when modifying fieldFilters");
        } catch (UnsupportedOperationException ignored) {
        }

        // Map – methodFilters
        @SuppressWarnings("unchecked")
        Map<Class<?>, MethodFilter> mfMap = (Map<Class<?>, MethodFilter>) getOption.apply("methodFilters");
        assertTrue("methodFilters should be unmodifiable", Collections.unmodifiableMap(new HashMap<>()).getClass()
                .isInstance(mfMap));
        try {
            mfMap.put(String.class, new DefaultMethodFilter());
            fail("expected UnsupportedOperationException when modifying methodFilters");
        } catch (UnsupportedOperationException ignored) {
        }

        // Map – accessorFactories
        @SuppressWarnings("unchecked")
        Map<Class<?>, AccessorFactory> afMap = (Map<Class<?>, AccessorFactory>) getOption.apply("accessorFactories");
        assertTrue("accessorFactories should be unmodifiable", Collections.unmodifiableMap(new HashMap<>()).getClass()
                .isInstance(afMap));
        try {
            afMap.put(String.class, new IsMethodAccessorFactory());
            fail("expected UnsupportedOperationException when modifying accessorFactories");
        } catch (UnsupportedOperationException ignored) {
        }

        // ------------------------------------------------------------
        // 4. Verify that caches have been cleared (the options class
        //    contains a private 'cache' field that should be empty after build).
        // ------------------------------------------------------------
        // The cache field name in WriteOptions is "cache". If it does not exist,
        // the test simply skips this verification.
        try {
            Field cacheField = optClass.getDeclaredField("cache");
            cacheField.setAccessible(true);
            Object cache = cacheField.get(built);
            // The cache is expected to be a Map that is empty.
            if (cache instanceof Map) {
                assertTrue("cache should be empty after build", ((Map<?, ?>) cache).isEmpty());
            }
        } catch (NoSuchFieldException ignored) {
            // No cache field – nothing to assert.
        }
    }
}
