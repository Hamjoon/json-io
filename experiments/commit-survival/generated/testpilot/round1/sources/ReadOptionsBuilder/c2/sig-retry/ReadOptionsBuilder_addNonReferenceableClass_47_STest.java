package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNonReferenceableClass_47_STest {

    @Test
    public void testAddNonReferenceableClass() {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify the fluent API – the method should return the same builder instance
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(String.class);
        assertSame("addNonReferenceableClass must return the same builder for chaining", builder, returned);

        // Add a second class to the non‑referenceable list
        builder.addNonReferenceableClass(Integer.class);

        // Build the immutable ReadOptions instance
        ReadOptions options = builder.build();

        // Both classes added should be reported as non‑referenceable
        assertTrue("String should be marked as non‑referenceable",
                options.getNonReferenceableClasses().contains(String.class));
        assertTrue("Integer should be marked as non‑referenceable",
                options.getNonReferenceableClasses().contains(Integer.class));

        // A class that was not added must not be reported as non‑referenceable
        assertFalse("Object should NOT be marked as non‑referenceable",
                options.getNonReferenceableClasses().contains(Object.class));
    }
}
