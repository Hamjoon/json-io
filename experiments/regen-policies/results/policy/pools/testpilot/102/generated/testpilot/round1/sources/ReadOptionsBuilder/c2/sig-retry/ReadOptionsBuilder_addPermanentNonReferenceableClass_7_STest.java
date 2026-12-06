package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentNonReferenceableClass(Class)}.
 */
public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_STest {

    /**
     * Helper that uses reflection to obtain the immutable set of permanent non‑referenceable
     * classes from a {@link ReadOptions} instance. This avoids reliance on a public accessor
     * that may not exist in all library versions.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getPermanentNonReferenceableClasses(ReadOptions options) {
        try {
            Field field = ReadOptions.class.getDeclaredField("permanentNonReferenceableClasses");
            field.setAccessible(true);
            return (Set<Class<?>>) field.get(options);
        } catch (NoSuchFieldException e) {
            // If the field name changes in a future version, fail fast with a clear message.
            throw new AssertionError("ReadOptions does not contain the expected field 'permanentNonReferenceableClasses'", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access the permanentNonReferenceableClasses field", e);
        }
    }

    @Test
    public void testAddPermanentNonReferenceableClass() {
        // Create a fresh builder and verify the default set is empty
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions initialOptions = builder.build();
        Set<Class<?>> initialSet = getPermanentNonReferenceableClasses(initialOptions);
        assertTrue("Initial permanent non‑referenceable set should be empty", initialSet.isEmpty());

        // Add a class and verify it appears in the built options
        builder.addPermanentNonReferenceableClass(String.class);
        ReadOptions afterOneAdd = builder.build();
        Set<Class<?>> afterOneSet = getPermanentNonReferenceableClasses(afterOneAdd);
        assertThat("Set should contain the added class",
                afterOneSet, Matchers.containsInAnyOrder(String.class));

        // Add additional classes (the builder method does not support chaining, so call separately)
        builder.addPermanentNonReferenceableClass(Integer.class);
        builder.addPermanentNonReferenceableClass(Double.class);
        ReadOptions afterMultipleAdds = builder.build();
        Set<Class<?>> finalSet = getPermanentNonReferenceableClasses(afterMultipleAdds);
        assertThat("Set should contain all added classes",
                finalSet, Matchers.containsInAnyOrder(String.class, Integer.class, Double.class));
    }
}
