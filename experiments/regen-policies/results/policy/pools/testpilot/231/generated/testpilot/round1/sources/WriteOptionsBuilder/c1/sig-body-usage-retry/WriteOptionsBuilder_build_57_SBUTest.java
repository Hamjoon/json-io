package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.fail;

/**
 * Tests that {@link WriteOptionsBuilder#build()} returns a {@link WriteOptions}
 * instance whose internal collections are made unmodifiable.
 */
public class WriteOptionsBuilder_build_57_SBUTest {

    @Test
    public void testBuild() throws Exception {
        // ------------------------------------------------------------
        // Arrange – configure a builder with a few custom components
        // ------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // add a field filter for String.class
        builder.addFieldFilter(String.class, new EnumFieldFilter());

        // add a method filter for String.class
        builder.addMethodFilter(String.class, new DefaultMethodFilter());

        // add an accessor factory for String.class
        builder.addAccessorFactory(String.class, new GetMethodAccessorFactory());

        // ------------------------------------------------------------
        // Act – build the WriteOptions instance
        // ------------------------------------------------------------
        WriteOptions options = builder.build();

        // ------------------------------------------------------------
        // Assert – each mutable collection inside WriteOptions is now
        //          an unmodifiable view. Attempting to modify them must
        //          throw UnsupportedOperationException.
        // ------------------------------------------------------------

        // fieldFilters map
        Map<?, ?> fieldFilters = (Map<?, ?>) getPrivateField(options, "fieldFilters");
        assertUnmodifiableMap(fieldFilters, "fieldFilters");

        // methodFilters map
        Map<?, ?> methodFilters = (Map<?, ?>) getPrivateField(options, "methodFilters");
        assertUnmodifiableMap(methodFilters, "methodFilters");

        // accessorFactories map
        Map<?, ?> accessorFactories = (Map<?, ?>) getPrivateField(options, "accessorFactories");
        assertUnmodifiableMap(accessorFactories, "accessorFactories");

        // includedFieldNames set
        Set<?> includedFieldNames = (Set<?>) getPrivateField(options, "includedFieldNames");
        assertUnmodifiableSet(includedFieldNames, "includedFieldNames");

        // excludedFieldNames set
        Set<?> excludedFieldNames = (Set<?>) getPrivateField(options, "excludedFieldNames");
        assertUnmodifiableSet(excludedFieldNames, "excludedFieldNames");

        // nonStandardGetters map (if present)
        if (hasField(options, "nonStandardGetters")) {
            Map<?, ?> nonStandardGetters = (Map<?, ?>) getPrivateField(options, "nonStandardGetters");
            assertUnmodifiableMap(nonStandardGetters, "nonStandardGetters");
        }

        // notCustomWrittenClasses set (if present)
        if (hasField(options, "notCustomWrittenClasses")) {
            Set<?> notCustomWrittenClasses = (Set<?>) getPrivateField(options, "notCustomWrittenClasses");
            assertUnmodifiableSet(notCustomWrittenClasses, "notCustomWrittenClasses");
        }

        // nonRefClasses set (if present)
        if (hasField(options, "nonRefClasses")) {
            Set<?> nonRefClasses = (Set<?>) getPrivateField(options, "nonRefClasses");
            assertUnmodifiableSet(nonRefClasses, "nonRefClasses");
        }

        // customWrittenClasses map (if present)
        if (hasField(options, "customWrittenClasses")) {
            Map<?, ?> customWrittenClasses = (Map<?, ?>) getPrivateField(options, "customWrittenClasses");
            assertUnmodifiableMap(customWrittenClasses, "customWrittenClasses");
        }

        // customOptions map (if present)
        if (hasField(options, "customOptions")) {
            Map<?, ?> customOptions = (Map<?, ?>) getPrivateField(options, "customOptions");
            assertUnmodifiableMap(customOptions, "customOptions");
        }
    }

    // -----------------------------------------------------------------
    // Helper methods
    // -----------------------------------------------------------------

    private Object getPrivateField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    private boolean hasField(Object target, String name) {
        try {
            target.getClass().getDeclaredField(name);
            return true;
        } catch (NoSuchFieldException e) {
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    private void assertUnmodifiableMap(Map<?, ?> map, String mapName) {
        // The map should be an unmodifiable view – any mutating operation must fail.
        try {
            ((Map) map).put(Object.class, new StaticFieldFilter());
            fail("Expected UnsupportedOperationException when modifying " + mapName);
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
        // Also verify that the map is the exact type returned by Collections.unmodifiableMap
        if (!map.getClass().getName().startsWith("java.util.Collections$UnmodifiableMap")) {
            fail(mapName + " is not an unmodifiable map view");
        }
    }

    @SuppressWarnings("unchecked")
    private void assertUnmodifiableSet(Set<?> set, String setName) {
        try {
            ((Set) set).add("dummy");
            fail("Expected UnsupportedOperationException when modifying " + setName);
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
        // Verify the concrete class is the unmodifiable wrapper
        if (!set.getClass().getName().startsWith("java.util.Collections$Unmodifiable")) {
            fail(setName + " is not an unmodifiable set view");
        }
    }
}
