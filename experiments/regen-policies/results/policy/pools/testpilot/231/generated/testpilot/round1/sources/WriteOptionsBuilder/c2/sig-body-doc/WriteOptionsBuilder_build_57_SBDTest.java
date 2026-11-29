package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_57_SBDTest {

    @Test
    public void testBuild() throws Exception {
        // Create a builder and add a few custom objects so that the resulting
        // WriteOptions contains non‑empty collections before they are sealed.
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .withFieldFilter("myEnum", new EnumFieldFilter())
                .withMethodFilter("default", new DefaultMethodFilter())
                .withAccessorFactory("myFactory", (AccessorFactory) (type, name) -> null);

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
        Map<String, ?> fieldFilters = (Map<String, ?>) fieldFiltersField.get(options);
        assertNotNull("fieldFilters map should exist", fieldFilters);
        assertEquals("fieldFilters map should contain the entry added via the builder",
                1, fieldFilters.size());
        try {
            fieldFilters.put("another", new EnumFieldFilter());
            fail("fieldFilters map must be unmodifiable after build()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 2. methodFilters
        Field methodFiltersField = WriteOptions.class.getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, ?> methodFilters = (Map<String, ?>) methodFiltersField.get(options);
        assertNotNull("methodFilters map should exist", methodFilters);
        assertEquals("methodFilters map should contain the entry added via the builder",
                1, methodFilters.size());
        try {
            methodFilters.put("another", new DefaultMethodFilter());
            fail("methodFilters map must be unmodifiable after build()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 3. accessorFactories
        Field accessorFactoriesField = WriteOptions.class.getDeclaredField("accessorFactories");
        accessorFactoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, ?> accessorFactories = (Map<String, ?>) accessorFactoriesField.get(options);
        assertNotNull("accessorFactories map should exist", accessorFactories);
        assertEquals("accessorFactories map should contain the entry added via the builder",
                1, accessorFactories.size());
        try {
            accessorFactories.put("another", (AccessorFactory) (type, name) -> null);
            fail("accessorFactories map must be unmodifiable after build()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // --------------------------------------------------------------------
        // Verify that the builder's internal caches have been cleared.  The
        // WriteOptions class holds a private method clearCaches() that the
        // builder invokes; we can confirm the effect by checking that the
        // internal cache field (named "caches") is empty after build().
        // --------------------------------------------------------------------
        Field cachesField = WriteOptions.class.getDeclaredField("caches");
        cachesField.setAccessible(true);
        Object caches = cachesField.get(options);
        // The concrete type of caches is implementation‑specific; we only need
        // to ensure it is not null and that its size is zero (i.e., cleared).
        if (caches instanceof java.util.Collection) {
            assertTrue("caches collection should be empty after build()", ((java.util.Collection<?>) caches).isEmpty());
        } else if (caches instanceof java.util.Map) {
            assertTrue("caches map should be empty after build()", ((java.util.Map<?, ?>) caches).isEmpty());
        } else {
            // If the implementation changes, at least verify the field is not null.
            assertNotNull("caches field should exist after build()", caches);
        }
    }
}
