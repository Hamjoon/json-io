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
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(String.class);

        // Assert: the builder returns itself for fluent chaining
        assertSame("addNonReferenceableClass should return the same builder instance", builder, returned);

        // Build the ReadOptions and verify the class is recorded as non‑referenceable
        ReadOptions options = builder.build();
        assertTrue("String.class should be marked as non‑referenceable",
                options.isNonReferenceable(String.class));

        // Verify that a class not added is *not* marked as non‑referenceable
        assertFalse("Integer.class should not be marked as non‑referenceable",
                options.isNonReferenceable(Integer.class));
    }
}
