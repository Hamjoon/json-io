package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonReferenceableClass_46_SDTest {

    @Test
    public void testAddNonReferenceableClass() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add a class that should be treated as non‑referenceable
        builder.addNonReferenceableClass(String.class);
        WriteOptions options = builder.build();

        // Assert: the built WriteOptions must contain the class in its
        //         non‑referenceable set.
        assertNotNull("WriteOptions should not be null", options);
        assertNotNull("Non‑referenceable class set should be initialized", options.getNonReferenceableClasses());
        assertTrue("String.class should be registered as non‑referenceable",
                options.getNonReferenceableClasses().contains(String.class));
    }
}
