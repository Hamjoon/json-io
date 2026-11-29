package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.FieldFilter;
import com.cedarsoftware.io.MethodFilter;
import com.cedarsoftware.io.AccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@link WriteOptionsBuilder#build()} method to ensure that the returned
 * {@link WriteOptions} instance has all its mutable collections wrapped as unmodifiable
 * and that the same instance is returned.
 */
public class WriteOptionsBuilder_build_55_SBDTest {

    @Test
    public void testBuild() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Access the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("Builder should contain a non‑null options instance", options);

        // Helper to set a field on the WriteOptions instance
        java.util.function.BiConsumer<String, Object> setOptionField = (fieldName, value) -> {
            try {
                Field f = options.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(options, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // Populate each mutable collection with a simple mutable instance
        setOptionField.accept("includedFieldNames", new HashMap<String, Set<String>>());
        setOptionField.accept("nonStandardGetters", new HashMap<String, String>());
        setOptionField.accept("aliasTypeNames", new HashMap<String, String>());
        setOptionField.accept("notCustomWrittenClasses", new HashSet<Class<?>>());
        setOptionField.accept("nonRefClasses", new HashSet<Class<?>>());
        setOptionField.accept("excludedFieldNames", new HashMap<String, Set<String>>());
        setOptionField.accept("fieldFilters", new HashMap<String, FieldFilter>());
        setOptionField.accept("methodFilters", new HashMap<String, MethodFilter>());
        setOptionField.accept("accessorFactories", new HashMap<String, AccessorFactory>());
        setOptionField.accept("customWrittenClasses", new HashMap<Class<?>, Object>());
        setOptionField.accept("customOptions", new HashMap<String, Object>());

        // Build the WriteOptions instance
        WriteOptions built = builder.build();

        // The builder should return the same instance it wrapped
        assertSame("build() should return the same WriteOptions instance held by the builder", options, built);

        // Helper to verify a map is unmodifiable
        java.util.function.Consumer<String> assertMapUnmodifiable = (fieldName) -> {
            try {
                Field f = built.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<Object, Object> map = (Map<Object, Object>) f.get(built);
                map.put(new Object(), new Object());
                fail("Map field '" + fieldName + "' should be unmodifiable");
            } catch (UnsupportedOperationException expected) {
                // expected
            } catch (Exception e) {
                fail("Unexpected exception while testing map field '" + fieldName + "': " + e);
            }
        };

        // Helper to verify a set is unmodifiable
        java.util.function.Consumer<String> assertSetUnmodifiable = (fieldName) -> {
            try {
                Field f = built.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Set<Object> set = (Set<Object>) f.get(built);
                set.add(new Object());
                fail("Set field '" + fieldName + "' should be unmodifiable");
            } catch (UnsupportedOperationException expected) {
                // expected
            } catch (Exception e) {
                fail("Unexpected exception while testing set field '" + fieldName + "': " + e);
            }
        };

        // Verify each collection is now unmodifiable
        assertMapUnmodifiable.accept("includedFieldNames");
        assertMapUnmodifiable.accept("nonStandardGetters");
        assertMapUnmodifiable.accept("aliasTypeNames");
        assertMapUnmodifiable.accept("excludedFieldNames");
        assertMapUnmodifiable.accept("fieldFilters");
        assertMapUnmodifiable.accept("methodFilters");
        assertMapUnmodifiable.accept("accessorFactories");
        assertMapUnmodifiable.accept("customWrittenClasses");
        assertMapUnmodifiable.accept("customOptions");

        assertSetUnmodifiable.accept("notCustomWrittenClasses");
        assertSetUnmodifiable.accept("nonRefClasses");
    }
}
