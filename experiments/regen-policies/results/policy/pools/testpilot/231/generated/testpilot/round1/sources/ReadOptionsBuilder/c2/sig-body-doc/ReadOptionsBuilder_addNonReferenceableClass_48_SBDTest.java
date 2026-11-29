package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNonReferenceableClass_48_SBDTest {

    @Test
    public void testAddNonReferenceableClass() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a class that should be treated as non‑referenceable
        builder.addNonReferenceableClass(String.class)
               .addNonReferenceableClass(Integer.class); // also test chaining

        // Build the options object to inspect the internal state
        ReadOptions options = builder.build();

        // Assert: the non‑referenceable class set contains the added classes
        assertNotNull("Options should not be null", options);
        assertTrue("String.class should be registered as non‑referenceable",
                options.getNonReferenceableClasses().contains(String.class));
        assertTrue("Integer.class should be registered as non‑referenceable",
                options.getNonReferenceableClasses().contains(Integer.class));

        // Also verify that the set size matches the number of added classes
        assertEquals("Exactly two classes should be registered",
                2, options.getNonReferenceableClasses().size());
    }
}
