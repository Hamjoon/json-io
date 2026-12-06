package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Set;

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

        // The ReadOptions API exposes the non‑referenceable classes via a Set.
        Set<Class<?>> nonReferenceable = options.getNonReferenceableClasses();

        assertTrue("String.class should be marked as non‑referenceable",
                nonReferenceable.contains(String.class));

        // Verify that a class not added is *not* marked as non‑referenceable
        assertFalse("Integer.class should not be marked as non‑referenceable",
                nonReferenceable.contains(Integer.class));
    }
}
