package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#addNonReferenceableClass(Class)}.
 */
public class WriteOptionsBuilder_addNonReferenceableClass_46_STest {

    // Simple dummy class used for testing
    private static class Dummy {}

    @Test
    public void testAddNonReferenceableClass() {
        // Create a builder – the library provides a static builder() method,
        // but a public constructor also works. Use whichever is available.
        WriteOptionsBuilder builder;
        try {
            // Prefer the static factory if it exists
            builder = (WriteOptionsBuilder) WriteOptionsBuilder.class
                    .getMethod("builder")
                    .invoke(null);
        } catch (Exception e) {
            // Fallback to the public no‑arg constructor
            builder = new WriteOptionsBuilder();
        }

        // Add the Dummy class as a non‑referenceable class
        builder.addNonReferenceableClass(Dummy.class);

        // Build the WriteOptions instance
        WriteOptions options = builder.build();

        // Verify that the Dummy class appears in the non‑referenceable set
        assertNotNull("WriteOptions should not be null", options);
        assertNotNull("Non‑referenceable class set should not be null",
                options.getNonReferenceableClasses());

        // Use Hamcrest matcher for clearer failure messages
        assertThat("Dummy class should be registered as non‑referenceable",
                options.getNonReferenceableClasses(),
                Matchers.hasItem(Dummy.class));
    }
}
