package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_55_SBDTest {

    @Test
    public void testBuild() throws Exception {
        // Build a WriteOptions instance using the builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Add a dummy field filter and method filter so that the internal maps are non‑empty
        builder.withFieldFilter("dummyField", Mockito.mock(FieldFilter.class));
        builder.withMethodFilter("dummyMethod", Mockito.mock(MethodFilter.class));
        builder.withAccessorFactory(Object.class, Mockito.mock(AccessorFactory.class));

        // Build the immutable WriteOptions
        WriteOptions options = builder.build();

        assertNotNull("WriteOptions should not be null", options);

        // -----------------------------------------------------------------
        // Verify that the internal collections are unmodifiable.
        // The WriteOptions class stores these collections in private fields.
        // We use reflection to obtain them and then attempt a mutation,
        // expecting an UnsupportedOperationException.
        // -----------------------------------------------------------------

        // 1. fieldFilters map
        Field fieldFiltersField = WriteOptions.class.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(options);
        assertNotNull("fieldFilters map should be present", fieldFilters);
        try {
            fieldFilters.put("newField", Mockito.mock(FieldFilter.class));
            fail("fieldFilters map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // 2. methodFilters map
        Field methodFiltersField = WriteOptions.class.getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);
        assertNotNull("methodFilters map should be present", methodFilters);
        try {
            methodFilters.put("newMethod", Mockito.mock(MethodFilter.class));
            fail("methodFilters map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // 3. accessorFactories map
        Field accessorFactoriesField = WriteOptions.class.getDeclaredField("accessorFactories");
        accessorFactoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, AccessorFactory> accessorFactories = (Map<Class<?>, AccessorFactory>) accessorFactoriesField.get(options);
        assertNotNull("accessorFactories map should be present", accessorFactories);
        try {
            accessorFactories.put(String.class, Mockito.mock(AccessorFactory.class));
            fail("accessorFactories map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // 4. Verify that caches have been cleared.
        // WriteOptions has a method clearCaches() that empties internal caches.
        // After build() the caches should be empty; we can invoke the method
        // and ensure it does not throw and that subsequent calls still succeed.
        // (The actual cache contents are not exposed, so we simply ensure the
        // method can be called without error.)
        options.clearCaches(); // should be a no‑op after build
    }
}
