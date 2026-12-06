package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addNonReferenceableClass(Class)}.
 */
public class WriteOptionsBuilder_addNonReferenceableClass_46_STest {

    // Simple dummy class used for testing
    private static class Dummy {}

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Obtain a builder instance – use the static factory method if present,
        // otherwise fall back to the public no‑arg constructor.
        WriteOptionsBuilder builder;
        try {
            builder = (WriteOptionsBuilder) WriteOptionsBuilder.class
                    .getMethod("builder")
                    .invoke(null);
        } catch (Exception e) {
            builder = new WriteOptionsBuilder();
        }

        // Register Dummy as a non‑referenceable class
        builder.addNonReferenceableClass(Dummy.class);

        // Build the WriteOptions instance
        WriteOptions options = builder.build();

        // The WriteOptions class does not expose a public getter for the
        // non‑referenceable set, so we retrieve it via reflection.
        Field nrField = WriteOptions.class.getDeclaredField("nonReferenceableClasses");
        nrField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonReferenceable = (Set<Class<?>>) nrField.get(options);

        // Basic sanity checks
        assertNotNull("WriteOptions should not be null", options);
        assertNotNull("Non‑referenceable class set should not be null", nonReferenceable);

        // Verify that Dummy was correctly added
        assertTrue("Dummy class should be registered as non‑referenceable",
                nonReferenceable.contains(Dummy.class));
    }
}
