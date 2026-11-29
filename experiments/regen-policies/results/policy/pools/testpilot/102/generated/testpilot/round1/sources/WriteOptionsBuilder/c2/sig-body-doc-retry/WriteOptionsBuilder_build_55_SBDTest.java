package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_55_SBDTest {

    @Test
    public void testBuild() {
        // ------------------------------------------------------------
        // Arrange – configure a builder with a variety of options
        // ------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // add a field filter
        builder.withFieldFilter(String.class, new EnumFieldFilter());

        // add a method filter
        builder.withMethodFilter(String.class, new DefaultMethodFilter());

        // add an accessor factory
        builder.withAccessorFactory(String.class, new GetMethodAccessorFactory());

        // include and exclude some field names
        builder.withIncludedFieldNames(String.class,
                new HashSet<>(Collections.singletonList("included")));
        builder.withExcludedFieldNames(String.class,
                new HashSet<>(Collections.singletonList("excluded")));

        // ------------------------------------------------------------
        // Act – build the immutable WriteOptions instance
        // ------------------------------------------------------------
        WriteOptions options = builder.build();

        // ------------------------------------------------------------
        // Assert – the internal collections must be unmodifiable
        // ------------------------------------------------------------
        Map<Class<?>, ?> fieldFilters = options.getFieldFilters();
        Map<Class<?>, ?> methodFilters = options.getMethodFilters();
        Map<Class<?>, ?> accessorFactories = options.getAccessorFactories();
        Map<Class<?>, Set<String>> includedFieldNames = options.getIncludedFieldNames();
        Map<Class<?>, Set<String>> excludedFieldNames = options.getExcludedFieldNames();

        assertTrue("fieldFilters should be unmodifiable", isUnmodifiable(fieldFilters));
        assertTrue("methodFilters should be unmodifiable", isUnmodifiable(methodFilters));
        assertTrue("accessorFactories should be unmodifiable", isUnmodifiable(accessorFactories));
        assertTrue("includedFieldNames should be unmodifiable", isUnmodifiable(includedFieldNames));
        assertTrue("excludedFieldNames should be unmodifiable", isUnmodifiable(excludedFieldNames));

        // Verify that the values we supplied are present
        assertEquals("EnumFieldFilter should be stored for String.class",
                EnumFieldFilter.class,
                fieldFilters.get(String.class).getClass());

        assertEquals("DefaultMethodFilter should be stored for String.class",
                DefaultMethodFilter.class,
                methodFilters.get(String.class).getClass());

        assertEquals("GetMethodAccessorFactory should be stored for String.class",
                GetMethodAccessorFactory.class,
                accessorFactories.get(String.class).getClass());

        // ------------------------------------------------------------
        // Negative tests – attempts to modify must throw UnsupportedOperationException
        // ------------------------------------------------------------
        try {
            fieldFilters.put(Integer.class, new EnumFieldFilter());
            fail("Expected UnsupportedOperationException when modifying fieldFilters");
        } catch (UnsupportedOperationException ignored) { }

        try {
            includedFieldNames.get(String.class).add("newField");
            fail("Expected UnsupportedOperationException when modifying includedFieldNames set");
        } catch (UnsupportedOperationException ignored) { }
    }

    /**
     * Helper that returns true if the supplied object behaves like an unmodifiable {@link Map}
     * (i.e., a put operation throws {@link UnsupportedOperationException}).
     */
    private boolean isUnmodifiable(Object mapObj) {
        if (!(mapObj instanceof Map)) {
            return false;
        }
        Map<?, ?> map = (Map<?, ?>) mapObj;
        try {
            map.put(new Object(), new Object());
            return false;               // put succeeded – not unmodifiable
        } catch (UnsupportedOperationException e) {
            return true;                // expected behaviour
        } catch (Exception e) {
            return false;               // any other exception means we cannot treat it as unmodifiable
        }
    }
}
