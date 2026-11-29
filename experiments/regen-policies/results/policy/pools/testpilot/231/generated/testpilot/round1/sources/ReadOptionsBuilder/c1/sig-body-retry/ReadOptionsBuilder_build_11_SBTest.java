package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SBTest {

    @Test
    public void testBuild() throws Exception {
        // Build a ReadOptions instance using the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // Helper to fetch a private field value via reflection
        java.util.function.Function<String, Object> getField = name -> {
            try {
                Field f = ReadOptions.class.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(options);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // 1. Verify that aliasTypeNames is an unmodifiable Map
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) getField.apply("aliasTypeNames");
        assertNotNull(aliasMap);
        assertTrue("aliasTypeNames should be unmodifiable", isUnmodifiable(aliasMap));

        // 2. Verify that fieldFilters is an unmodifiable Collection
        @SuppressWarnings("unchecked")
        Collection<FieldFilter> filterList = (Collection<FieldFilter>) getField.apply("fieldFilters");
        assertNotNull(filterList);
        assertTrue("fieldFilters should be unmodifiable", isUnmodifiable(filterList));

        // 3. Verify that customOptions is an unmodifiable Map
        @SuppressWarnings("unchecked")
        Map<String, Object> customOpts = (Map<String, Object>) getField.apply("customOptions");
        assertNotNull(customOpts);
        assertTrue("customOptions should be unmodifiable", isUnmodifiable(customOpts));
    }

    /**
     * Checks whether a collection (Map, List, Set, etc.) throws
     * UnsupportedOperationException when a mutating operation is attempted.
     */
    private boolean isUnmodifiable(Object collection) {
        try {
            if (collection instanceof Map) {
                // Using null values works for any reference type and still triggers the exception on unmodifiable maps
                ((Map<?, ?>) collection).put(null, null);
            } else if (collection instanceof java.util.List) {
                ((java.util.List<?>) collection).add(null);
            } else if (collection instanceof java.util.Set) {
                ((java.util.Set<?>) collection).add(null);
            } else if (collection instanceof java.util.Collection) {
                ((java.util.Collection<?>) collection).add(null);
            } else {
                // Unknown type – assume mutable
                return false;
            }
        } catch (UnsupportedOperationException expected) {
            return true;
        } catch (Exception e) {
            // Any other exception means the collection is not behaving as expected
            return false;
        }
        // If no exception was thrown, the collection is mutable
        return false;
    }
}
