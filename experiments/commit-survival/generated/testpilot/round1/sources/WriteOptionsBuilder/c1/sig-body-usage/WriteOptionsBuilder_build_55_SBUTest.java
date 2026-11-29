package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.fail;

/**
 * Tests the {@link WriteOptionsBuilder#build()} method to ensure that the returned {@link WriteOptions}
 * contains unmodifiable collections as documented.
 */
public class WriteOptionsBuilder_build_55_SBUTest {

    @Test
    public void testBuild() {
        // Build a WriteOptions instance using the builder (no custom configuration needed for this test)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options = builder.build();

        // Verify that each collection exposed by WriteOptions is unmodifiable.
        // The WriteOptions API provides getters for the internal collections; we use them directly.

        // 1. includedFieldNames (Map<String, Set<String>>)
        Map<String, Set<String>> included = options.getIncludedFieldNames();
        try {
            included.put("dummy", Collections.emptySet());
            fail("includedFieldNames map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // 2. nonStandardGetters (Map<String, String>)
        Map<String, String> nonStandard = options.getNonStandardGetters();
        try {
            nonStandard.put("key", "value");
            fail("nonStandardGetters map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // 3. aliasTypeNames (Map<String, String>)
        Map<String, String> alias = options.getAliasTypeNames();
        try {
            alias.put("A", "B");
            fail("aliasTypeNames map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // 4. notCustomWrittenClasses (Set<Class<?>>)
        Set<Class<?>> notCustom = options.getNotCustomWrittenClasses();
        try {
            notCustom.add(String.class);
            fail("notCustomWrittenClasses set should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // 5. nonRefClasses (Set<Class<?>>)
        Set<Class<?>> nonRef = options.getNonRefClasses();
        try {
            nonRef.add(Integer.class);
            fail("nonRefClasses set should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // 6. excludedFieldNames (Map<String, Set<String>>)
        Map<String, Set<String>> excluded = options.getExcludedFieldNames();
        try {
            excluded.put("X", Collections.emptySet());
            fail("excludedFieldNames map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // 7. fieldFilters (Map<String, FieldFilter>)
        Map<String, FieldFilter> fieldFilters = options.getFieldFilters();
        try {
            fieldFilters.put("Y", new EnumFieldFilter());
            fail("fieldFilters map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // 8. methodFilters (Map<String, MethodFilter>)
        Map<String, MethodFilter> methodFilters = options.getMethodFilters();
        try {
            methodFilters.put("Z", new DefaultMethodFilter());
            fail("methodFilters map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // 9. accessorFactories (Map<String, AccessorFactory>)
        Map<String, AccessorFactory> accessorFactories = options.getAccessorFactories();
        try {
            accessorFactories.put("A", new GetMethodAccessorFactory());
            fail("accessorFactories map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // 10. customWrittenClasses (Map<Class<?>, Object>)
        Map<Class<?>, Object> customWritten = options.getCustomWrittenClasses();
        try {
            customWritten.put(Object.class, new Object());
            fail("customWrittenClasses map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // 11. customOptions (Map<String, Object>)
        Map<String, Object> customOpts = options.getCustomOptions();
        try {
            customOpts.put("opt", new Object());
            fail("customOptions map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }
    }
}
