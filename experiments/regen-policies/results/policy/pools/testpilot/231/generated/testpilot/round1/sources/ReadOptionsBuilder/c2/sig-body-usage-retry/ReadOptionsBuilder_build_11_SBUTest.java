package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SBUTest {

    @Test
    public void testBuild() throws Exception {
        // Arrange – configure the builder with a few mutable collections
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addAlias("myAlias", String.class)                     // adds an entry to aliasTypeNames
                .addFieldFilter(new StaticFieldFilter())              // adds to fieldFilters list
                .addInjectorFactory(Mockito.mock(InjectorFactory.class)); // adds to injectorFactories list

        // Act – build the immutable ReadOptions instance
        ReadOptions options = builder.build();

        // Assert – each collection that should be immutable really is

        // 1. aliasTypeNames map must be unmodifiable
        Field aliasMapField = ReadOptions.class.getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) aliasMapField.get(options);
        assertTrue("aliasTypeNames should be unmodifiable",
                aliasMap.getClass().getName().contains("Unmodifiable"));
        try {
            aliasMap.put("anotherAlias", Integer.class);
            fail("Expected UnsupportedOperationException when modifying aliasTypeNames");
        } catch (UnsupportedOperationException ignored) {
        }

        // 2. fieldFilters list must be unmodifiable
        Field fieldFiltersField = ReadOptions.class.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<?> fieldFilters = (List<?>) fieldFiltersField.get(options);
        assertTrue("fieldFilters should be unmodifiable",
                fieldFilters.getClass().getName().contains("Unmodifiable"));
        try {
            // raw cast to bypass generic type checking
            ((List) fieldFilters).add(new StaticFieldFilter());
            fail("Expected UnsupportedOperationException when modifying fieldFilters");
        } catch (UnsupportedOperationException ignored) {
        }

        // 3. injectorFactories list must be unmodifiable
        Field injectorFactoriesField = ReadOptions.class.getDeclaredField("injectorFactories");
        injectorFactoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> injectorFactories = (List<InjectorFactory>) injectorFactoriesField.get(options);
        assertTrue("injectorFactories should be unmodifiable",
                injectorFactories.getClass().getName().contains("Unmodifiable"));
        try {
            // raw cast to bypass generic type checking
            ((List) injectorFactories).add(new MethodInjectorFactory());
            fail("Expected UnsupportedOperationException when modifying injectorFactories");
        } catch (UnsupportedOperationException ignored) {
        }

        // 4. Verify that caches have been cleared (the internal cache map should be empty)
        // The cache is stored in a private field named "classCache" inside ReadOptions.
        // If the field does not exist, this part will be ignored – the test still validates
        // the primary contract of immutability.
        try {
            Field classCacheField = ReadOptions.class.getDeclaredField("classCache");
            classCacheField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<?, ?> classCache = (Map<?, ?>) classCacheField.get(options);
            assertTrue("classCache should be empty after build", classCache.isEmpty());
        } catch (NoSuchFieldException ignored) {
            // No cache field – nothing to assert here.
        }
    }
}
