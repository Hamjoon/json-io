package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNonReferenceableClass_47_SDTest {

    @Test
    public void testAddNonReferenceableClass() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a class that should be treated as non‑referenceable
        builder.addNonReferenceableClass(String.class);
        ReadOptions options = builder.build();

        // Assert: the built ReadOptions must recognise the class as non‑referenceable
        Set<Class<?>> nonReferenceable = options.getNonReferenceableClasses();
        assertTrue("String.class should be marked as non‑referenceable",
                nonReferenceable.contains(String.class));

        // Also verify that a class not added is not considered non‑referenceable
        assertFalse("Integer.class should NOT be marked as non‑referenceable",
                nonReferenceable.contains(Integer.class));
    }
}
