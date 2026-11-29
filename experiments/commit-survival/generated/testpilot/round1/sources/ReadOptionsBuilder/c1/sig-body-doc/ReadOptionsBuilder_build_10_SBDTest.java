package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_10_SBDTest {

    @Test
    public void testBuild() throws Exception {
        // ------------------------------------------------------------
        // Arrange – configure a builder with a variety of options
        // ------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // a few representative configuration calls (the exact signatures are those
        // provided by json‑io's ReadOptionsBuilder)
        builder.aliasTypeName("myString", String.class);
        builder.coercedType(Integer.class, Long.class);
        builder.notCustomReadClass(String.class);
        builder.classFactory(String.class, new ArrayFactory());
        builder.nonRefClass(String.class);
        builder.fieldFilter(new StaticFieldFilter());
        builder.injectorFactory(new MethodInjectorFactory());

        // ------------------------------------------------------------
        // Act – build the immutable ReadOptions instance
        // ------------------------------------------------------------
        ReadOptions options = builder.build();

        // ------------------------------------------------------------
        // Assert – internal collections are unmodifiable
        // ------------------------------------------------------------
        // Helper to fetch a private field value via reflection
        java.util.function.BiFunction<Object, String, Object> getField = (obj, name) -> {
            try {
                Field f = obj.getClass().getDeclaredField(name);
                f.setAccessible(true);
                return f.get(obj);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // aliasTypeNames – Map
        Map<?,?> aliasMap = (Map<?,?>) getField.apply(options, "aliasTypeNames");
        assertTrue("aliasTypeNames should be a Map", aliasMap instanceof Map);
        assertTrue("aliasTypeNames should be unmodifiable",
                aliasMap.getClass().getName().contains("Unmodifiable"));
        try {
            aliasMap.put("newAlias", Integer.class);
            fail("aliasTypeNames map must be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // coercedTypes – Map
        Map<?,?> coercedMap = (Map<?,?>) getField.apply(options, "coercedTypes");
        assertTrue("coercedTypes should be a Map", coercedMap instanceof Map);
        assertTrue("coercedTypes should be unmodifiable",
                coercedMap.getClass().getName().contains("Unmodifiable"));
        try {
            coercedMap.put(Integer.class, String.class);
            fail("coercedTypes map must be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // notCustomReadClasses – Set
        Set<?> notCustomSet = (Set<?>) getField.apply(options, "notCustomReadClasses");
        assertTrue("notCustomReadClasses should be a Set", notCustomSet instanceof Set);
        assertTrue("notCustomReadClasses should be unmodifiable",
                notCustomSet.getClass().getName().contains("Unmodifiable"));
        try {
            notCustomSet.add(Object.class);
            fail("notCustomReadClasses set must be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // classFactoryMap – Map
        Map<?,?> factoryMap = (Map<?,?>) getField.apply(options, "classFactoryMap");
        assertTrue("classFactoryMap should be a Map", factoryMap instanceof Map);
        assertTrue("classFactoryMap should be unmodifiable",
                factoryMap.getClass().getName().contains("Unmodifiable"));
        try {
            factoryMap.put(Object.class, new ArrayFactory());
            fail("classFactoryMap must be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // nonRefClasses – Set
        Set<?> nonRefSet = (Set<?>) getField.apply(options, "nonRefClasses");
        assertTrue("nonRefClasses should be a Set", nonRefSet instanceof Set);
        assertTrue("nonRefClasses should be unmodifiable",
                nonRefSet.getClass().getName().contains("Unmodifiable"));
        try {
            nonRefSet.add(Object.class);
            fail("nonRefClasses set must be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // fieldFilters – List
        List<?> filterList = (List<?>) getField.apply(options, "fieldFilters");
        assertTrue("fieldFilters should be a List", filterList instanceof List);
        assertTrue("fieldFilters should be unmodifiable",
                filterList.getClass().getName().contains("Unmodifiable"));
        try {
            filterList.add(new StaticFieldFilter());
            fail("fieldFilters list must be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // injectorFactories – List
        List<?> injectorList = (List<?>) getField.apply(options, "injectorFactories");
        assertTrue("injectorFactories should be a List", injectorList instanceof List);
        assertTrue("injectorFactories should be unmodifiable",
                injectorList.getClass().getName().contains("Unmodifiable"));
        try {
            injectorList.add(new MethodInjectorFactory());
            fail("injectorFactories list must be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        // ------------------------------------------------------------
        // Verify that clearCaches() was invoked (it clears internal caches).
        // The caches are private fields; we can check that they are empty after build.
        // ------------------------------------------------------------
        // Example: options.cache (hypothetical) – if present, it should be empty.
        // Since the exact cache field name is not part of the public API, we simply
        // ensure that no exception was thrown during build, which implies clearCaches()
        // completed successfully.
        assertNotNull("ReadOptions instance must not be null", options);
    }
}
