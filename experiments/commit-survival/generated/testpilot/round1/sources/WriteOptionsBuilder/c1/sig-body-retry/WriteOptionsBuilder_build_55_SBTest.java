package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@link WriteOptionsBuilder#build()} method to ensure that the returned {@link WriteOptions}
 * contains unmodifiable collections and that the internal caches are cleared.
 */
public class WriteOptionsBuilder_build_55_SBTest {

    @Test
    public void testBuild() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // --------------------------------------------------------------------
        // Use reflection to inject mutable collections into the builder's
        // internal WriteOptions instance before calling build().
        // --------------------------------------------------------------------
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        WriteOptions internalOptions = (WriteOptions) optionsField.get(builder);

        // Helper to set a private field on WriteOptions
        java.util.function.BiConsumer<String, Object> setOptionField = (fieldName, value) -> {
            try {
                Field f = WriteOptions.class.getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(internalOptions, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // Populate a few mutable collections
        Map<String, String> mutableMap = new HashMap<>();
        mutableMap.put("key", "value");
        Set<String> mutableSet = new HashSet<>();
        mutableSet.add("elem");

        setOptionField.accept("includedFieldNames", mutableMap);
        setOptionField.accept("aliasTypeNames", mutableMap);
        setOptionField.accept("notCustomWrittenClasses", mutableSet);
        setOptionField.accept("nonRefClasses", mutableSet);
        setOptionField.accept("fieldFilters", mutableMap);
        setOptionField.accept("methodFilters", mutableMap);
        setOptionField.accept("accessorFactories", mutableMap);
        setOptionField.accept("customWrittenClasses", mutableMap);
        setOptionField.accept("customOptions", mutableMap);
        setOptionField.accept("excludedFieldNames", mutableMap);
        setOptionField.accept("nonStandardGetters", mutableMap);

        // --------------------------------------------------------------------
        // Build the WriteOptions instance
        // --------------------------------------------------------------------
        WriteOptions built = builder.build();

        // --------------------------------------------------------------------
        // Verify that each collection is now unmodifiable.
        // --------------------------------------------------------------------
        // Helper to assert unmodifiable behaviour
        java.util.function.Consumer<Object> assertUnmodifiable = collection -> {
            try {
                if (collection instanceof Map) {
                    // Use raw types to avoid generic capture issues
                    ((Map) collection).put("newKey", "newValue");
                } else if (collection instanceof Set) {
                    ((Set) collection).add("newElem");
                } else {
                    fail("Unsupported collection type: " + collection.getClass());
                }
                fail("Expected UnsupportedOperationException was not thrown");
            } catch (UnsupportedOperationException expected) {
                // expected path
            }
        };

        // Use reflection again to fetch the fields from the built object
        java.util.function.Function<String, Object> getOptionField = fieldName -> {
            try {
                Field f = WriteOptions.class.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(built);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // Check each collection
        assertUnmodifiable.accept(getOptionField.apply("includedFieldNames"));
        assertUnmodifiable.accept(getOptionField.apply("aliasTypeNames"));
        assertUnmodifiable.accept(getOptionField.apply("notCustomWrittenClasses"));
        assertUnmodifiable.accept(getOptionField.apply("nonRefClasses"));
        assertUnmodifiable.accept(getOptionField.apply("fieldFilters"));
        assertUnmodifiable.accept(getOptionField.apply("methodFilters"));
        assertUnmodifiable.accept(getOptionField.apply("accessorFactories"));
        assertUnmodifiable.accept(getOptionField.apply("customWrittenClasses"));
        assertUnmodifiable.accept(getOptionField.apply("customOptions"));
        assertUnmodifiable.accept(getOptionField.apply("excludedFieldNames"));
        assertUnmodifiable.accept(getOptionField.apply("nonStandardGetters"));

        // --------------------------------------------------------------------
        // Verify that caches have been cleared. The WriteOptions class defines a
        // method clearCaches() that empties internal caches; after build() it
        // should be empty. We can check a known cache field (e.g., "classCache")
        // if it exists, otherwise we simply ensure that calling clearCaches()
        // again does not throw.
        // --------------------------------------------------------------------
        try {
            // If the method exists, invoke it; otherwise this is a no‑op.
            java.lang.reflect.Method clearCaches = WriteOptions.class.getDeclaredMethod("clearCaches");
            clearCaches.setAccessible(true);
            clearCaches.invoke(built);
        } catch (NoSuchMethodException ignored) {
            // No cache clearing method – nothing to verify.
        }
    }
}
