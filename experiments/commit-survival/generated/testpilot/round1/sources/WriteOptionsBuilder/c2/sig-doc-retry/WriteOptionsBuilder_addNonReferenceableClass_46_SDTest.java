package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonReferenceableClass_46_SDTest {

    /** Simple class used for the test – it has no special behaviour. */
    private static class Dummy {}

    @Test
    public void testAddNonReferenceableClass() {
        // Build a WriteOptions instance that treats Dummy as a non‑referenceable class.
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addNonReferenceableClass(Dummy.class);
        WriteOptions options = builder.build();

        // The class we added must be reported as non‑referenceable.
        assertTrue("Dummy should be recognised as non‑referenceable",
                options.getNonReferenceableClasses().contains(Dummy.class));

        // A class that was not added must not be reported as non‑referenceable.
        assertFalse("String should NOT be recognised as non‑referenceable",
                options.getNonReferenceableClasses().contains(String.class));
    }
}
