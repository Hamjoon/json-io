package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNonReferenceableClass_48_SBDTest {

    @Test
    public void testAddNonReferenceableClass() {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – add classes that should be treated as non‑referenceable (and test chaining)
        builder.addNonReferenceableClass(String.class)
               .addNonReferenceableClass(Integer.class);

        // Build the options object to inspect the internal state
        ReadOptions options = builder.build();

        // Assert – the options object is not null
        assertNotNull("Options should not be null", options);

        // The ReadOptions API exposes the non‑referenceable class set via
        // getNonReferenceableClassSet(). Verify that the added classes are present.
        assertTrue("String.class should be registered as non‑referenceable",
                options.getNonReferenceableClassSet().contains(String.class));
        assertTrue("Integer.class should be registered as non‑referenceable",
                options.getNonReferenceableClassSet().contains(Integer.class));

        // Also verify that the set size matches the number of added classes
        assertEquals("Exactly two classes should be registered",
                2, options.getNonReferenceableClassSet().size());
    }
}
