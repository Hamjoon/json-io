package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.fail;

/**
 * Tests that the collections returned by {@link WriteOptionsBuilder#build()} are
 * unmodifiable. The {@link WriteOptions} class in this project does not expose
 * public getter methods for its internal collections, so the test accesses the
 * fields directly via reflection.
 */
public class WriteOptionsBuilder_build_55_SBUTest {

    @Test
    public void testBuild() throws Exception {
        // Build a WriteOptions instance using the builder (no custom configuration needed for this test)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options = builder.build();

        // -----------------------------------------------------------------
        // Helper to fetch a field value via reflection (the fields are package‑private)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<String, Set<String>> included = (Map<String, Set<String>>) getField(options, "includedFieldNames");
        try {
            included.put("dummy", Collections.emptySet());
            fail("includedFieldNames map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        @SuppressWarnings("unchecked")
        Map<String, String> nonStandard = (Map<String, String>) getField(options, "nonStandardGetters");
        try {
            nonStandard.put("key", "value");
            fail("nonStandardGetters map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        @SuppressWarnings("unchecked")
        Map<String, String> alias = (Map<String, String>) getField(options, "aliasTypeNames");
        try {
            alias.put("A", "B");
            fail("aliasTypeNames map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustom = (Set<Class<?>>) getField(options, "notCustomWrittenClasses");
        try {
            notCustom.add(String.class);
            fail("notCustomWrittenClasses set should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRef = (Set<Class<?>>) getField(options, "nonRefClasses");
        try {
            nonRef.add(Integer.class);
            fail("nonRefClasses set should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        @SuppressWarnings("unchecked")
        Map<String, Set<String>> excluded = (Map<String, Set<String>>) getField(options, "excludedFieldNames");
        try {
            excluded.put("X", Collections.emptySet());
            fail("excludedFieldNames map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // The filter maps are declared with generic types, but we can treat them as raw maps
        @SuppressWarnings("unchecked")
        Map<String, Object> fieldFilters = (Map<String, Object>) getField(options, "fieldFilters");
        try {
            fieldFilters.put("Y", new Object());
            fail("fieldFilters map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> methodFilters = (Map<String, Object>) getField(options, "methodFilters");
        try {
            methodFilters.put("Z", new Object());
            fail("methodFilters map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> accessorFactories = (Map<String, Object>) getField(options, "accessorFactories");
        try {
            accessorFactories.put("A", new Object());
            fail("accessorFactories map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> customWritten = (Map<Class<?>, Object>) getField(options, "customWrittenClasses");
        try {
            customWritten.put(Object.class, new Object());
            fail("customWrittenClasses map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> customOpts = (Map<String, Object>) getField(options, "customOptions");
        try {
            customOpts.put("opt", new Object());
            fail("customOptions map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    /**
     * Retrieves the value of a (possibly non‑public) field from the given object.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the field's value
     * @throws Exception if the field cannot be accessed
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
