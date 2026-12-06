package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReadOptionsBuilder_addNonReferenceableClass_48_STest {

    @Test
    public void testAddNonReferenceableClass() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a class and capture the returned builder (fluent API)
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(String.class);

        // Verify that the fluent return is the same instance
        assertSame("addNonReferenceableClass should return the same builder instance", builder, returned);

        // Add a second class to ensure the internal collection can hold multiple entries
        builder.addNonReferenceableClass(Integer.class);

        // Build the ReadOptions to inspect the configured non‑referenceable classes
        ReadOptions options = builder.build();

        // Retrieve the set of non‑referenceable classes via reflection (covers API variations)
        Set<Class<?>> nonReferenceable = getNonReferenceableClasses(options);

        // Assert: the options contain both classes we added
        assertNotNull("ReadOptions should not be null", options);
        assertThat("Non‑referenceable classes should contain String.class",
                nonReferenceable, hasItem(String.class));
        assertThat("Non‑referenceable classes should contain Integer.class",
                nonReferenceable, hasItem(Integer.class));

        // Assert: the collection size matches the number of distinct classes added
        assertEquals("There should be exactly two non‑referenceable classes",
                2, nonReferenceable.size());
    }

    /**
     * Helper that obtains the set of non‑referenceable classes from a {@link ReadOptions}
     * instance. It first tries to call a public accessor method (if present) and,
     * failing that, falls back to direct field access via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getNonReferenceableClasses(ReadOptions options) {
        try {
            // Preferred: a public getter (newer versions)
            Method getter = options.getClass().getMethod("getNonReferenceableClasses");
            return (Set<Class<?>>) getter.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // Older versions may expose the field directly
            try {
                Field field = options.getClass().getDeclaredField("nonReferenceableClasses");
                field.setAccessible(true);
                return (Set<Class<?>>) field.get(options);
            } catch (Exception e) {
                throw new RuntimeException("Unable to obtain non‑referenceable classes from ReadOptions", e);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error invoking getNonReferenceableClasses()", e);
        }
    }
}
