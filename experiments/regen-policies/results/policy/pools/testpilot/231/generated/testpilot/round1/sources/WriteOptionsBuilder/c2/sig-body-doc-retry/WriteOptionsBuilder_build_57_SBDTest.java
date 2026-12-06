package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_57_SBDTest {

    @Test
    public void testBuild() throws Exception {
        // Build a WriteOptions instance without adding any custom objects.
        // The purpose of the test is to verify that the internal collections
        // are sealed (made unmodifiable) after the build() call.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Build the immutable WriteOptions instance.
        WriteOptions options = builder.build();
        assertNotNull("build() must return a non‑null WriteOptions", options);

        // --------------------------------------------------------------------
        // Verify that the internal collections are now unmodifiable.  The
        // WriteOptions class does not expose these collections publicly, so we
        // reach in via reflection.  The same pattern is used for each collection
        // that the builder seals.
        // --------------------------------------------------------------------
        // 1. fieldFilters
        Field fieldFiltersField = WriteOptions.class.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> fieldFilters = (Map<String, Object>) fieldFiltersField.get(options);
        assertNotNull("fieldFilters map should exist", fieldFilters);
        assertEquals("fieldFilters map should be empty when no filters were added",
                0, fieldFilters.size());
        try {
            fieldFilters.put("any", new EnumFieldFilter());
            fail("fieldFilters map must be unmodifiable after build()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 2. methodFilters
        Field methodFiltersField = WriteOptions.class.getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> methodFilters = (Map<String, Object>) methodFiltersField.get(options);
        assertNotNull("methodFilters map should exist", methodFilters);
        assertEquals("methodFilters map should be empty when no filters were added",
                0, methodFilters.size());
        try {
            methodFilters.put("any", new DefaultMethodFilter());
            fail("methodFilters map must be unmodifiable after build()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 3. accessorFactories
        Field accessorFactoriesField = WriteOptions.class.getDeclaredField("accessorFactories");
        accessorFactoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> accessorFactories = (Map<String, Object>) accessorFactoriesField.get(options);
        assertNotNull("accessorFactories map should exist", accessorFactories);
        assertEquals("accessorFactories map should be empty when no factories were added",
                0, accessorFactories.size());
        try {
            accessorFactories.put("any", (AccessorFactory) (type, name) -> null);
            fail("accessorFactories map must be unmodifiable after build()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // --------------------------------------------------------------------
        // Verify that the builder's internal caches have been cleared.  The
        // WriteOptions class holds a private field named "caches".  We check
        // that it is either an empty collection or an empty map after build().
        // --------------------------------------------------------------------
        Field cachesField = WriteOptions.class.getDeclaredField("caches");
        cachesField.setAccessible(true);
        Object caches = cachesField.get(options);
        if (caches instanceof Collection) {
            assertTrue("caches collection should be empty after build()", ((Collection<?>) caches).isEmpty());
        } else if (caches instanceof Map) {
            assertTrue("caches map should be empty after build()", ((Map<?, ?>) caches).isEmpty());
        } else {
            // If the implementation changes, at least verify the field is not null.
            assertNotNull("caches field should exist after build()", caches);
        }
    }
}
