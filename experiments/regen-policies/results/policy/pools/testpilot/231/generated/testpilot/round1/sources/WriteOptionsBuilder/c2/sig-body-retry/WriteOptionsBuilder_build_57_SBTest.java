package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_57_SBTest {

    @Test
    public void testBuild() throws Exception {
        // Build a fresh WriteOptions instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options = builder.build();

        assertNotNull("build() must not return null", options);

        // Helper to assert that a collection/map is an unmodifiable view.
        // The unmodifiable wrappers created by java.util.Collections contain the word "Unmodifiable"
        // in their class name (e.g. java.util.Collections$UnmodifiableMap).
        BiConsumer<String, Object> assertUnmodifiable = (fieldName, value) -> {
            assertNotNull("Field '" + fieldName + "' should not be null", value);
            // The class name of the unmodifiable wrapper contains "Unmodifiable"
            assertTrue("Field '" + fieldName + "' should be an unmodifiable view",
                    value.getClass().getName().contains("Unmodifiable"));
        };

        // Verify a representative set of fields that the builder makes unmodifiable.
        // The WriteOptions class exposes these via getters; we use them instead of reflection.
        assertUnmodifiable.accept("aliasTypeNames", options.getAliasTypeNames());
        assertUnmodifiable.accept("fieldFilters", options.getFieldFilters());
        assertUnmodifiable.accept("methodFilters", options.getMethodFilters());
        assertUnmodifiable.accept("accessorFactories", options.getAccessorFactories());
        assertUnmodifiable.accept("customOptions", options.getCustomOptions());
        assertUnmodifiable.accept("includedFieldNames", options.getIncludedFieldNames());
        assertUnmodifiable.accept("excludedFieldNames", options.getExcludedFieldNames());
        assertUnmodifiable.accept("nonStandardGetters", options.getNonStandardGetters());
        assertUnmodifiable.accept("notCustomWrittenClasses", options.getNotCustomWrittenClasses());
        assertUnmodifiable.accept("nonRefClasses", options.getNonRefClasses());
        assertUnmodifiable.accept("customWrittenClasses", options.getCustomWrittenClasses());

        // Additionally, ensure that attempting to modify one of the maps throws UnsupportedOperationException.
        // We use the public getter for aliasTypeNames.
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) options.getAliasTypeNames();
        try {
            aliasMap.put("dummyKey", "dummyValue");
            fail("Modifying the unmodifiable aliasTypeNames map should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Verify that a Set is also unmodifiable by trying to add an element.
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) options.getNonRefClasses();
        try {
            nonRefSet.add(String.class);
            fail("Modifying the unmodifiable nonRefClasses set should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
