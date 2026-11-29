package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNonReferenceableClass_48_STest {

    @Test
    public void testAddNonReferenceableClass() {
        // Arrange: create a builder and a class to mark as non‑referenceable
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> nonRefClass = java.util.ArrayList.class;
        Class<?> otherClass   = java.util.HashMap.class;

        // Act: add the class and build the options
        builder.addNonReferenceableClass(nonRefClass);
        ReadOptions options = builder.build();

        // Assert: the added class is present in the non‑referenceable set
        assertTrue("ArrayList should be marked as non‑referenceable",
                options.getNonReferenceableClasses().contains(nonRefClass));

        // Assert: a class that was not added is not present in the non‑referenceable set
        assertFalse("HashMap should still be referenceable",
                options.getNonReferenceableClasses().contains(otherClass));
    }
}
