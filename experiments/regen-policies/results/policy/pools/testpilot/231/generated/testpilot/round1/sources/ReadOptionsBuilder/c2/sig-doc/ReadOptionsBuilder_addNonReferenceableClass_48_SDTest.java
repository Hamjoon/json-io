package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNonReferenceableClass_48_SDTest {

    @Test
    public void testAddNonReferenceableClass() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a class that should be treated as non‑referenceable
        builder.addNonReferenceableClass(String.class);
        // Adding a second class to ensure the internal collection can hold more than one entry
        builder.addNonReferenceableClass(Integer.class);

        // Build the immutable options object
        ReadOptions options = builder.build();

        // Assert: the options contain the classes we added
        assertNotNull("ReadOptions must not be null", options);
        assertTrue("String.class should be registered as non‑referenceable",
                options.getNonReferenceableClasses().contains(String.class));
        assertTrue("Integer.class should be registered as non‑referenceable",
                options.getNonReferenceableClasses().contains(Integer.class));

        // The collection should contain exactly the two classes we added (no duplicates, no extras)
        assertEquals("Unexpected number of non‑referenceable classes",
                2, options.getNonReferenceableClasses().size());
    }
}
