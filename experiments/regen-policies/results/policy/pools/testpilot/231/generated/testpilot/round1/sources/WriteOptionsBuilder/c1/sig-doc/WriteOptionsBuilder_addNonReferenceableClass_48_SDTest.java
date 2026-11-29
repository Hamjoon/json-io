package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonReferenceableClass_48_SDTest {

    // Simple class used for the test
    private static class Sample {}

    @Test
    public void testAddNonReferenceableClass() {
        // Build WriteOptions with Sample marked as non‑referenceable
        WriteOptions options = WriteOptionsBuilder.builder()
                .addNonReferenceableClass(Sample.class)
                .build();

        // The class we added must be reported as non‑referenceable
        assertTrue("Sample should be recognised as non‑referenceable",
                options.isNonReferenceable(Sample.class));

        // A class that was not added must not be reported as non‑referenceable
        assertFalse("String should not be recognised as non‑referenceable",
                options.isNonReferenceable(String.class));
    }
}
