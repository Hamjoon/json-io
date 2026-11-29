package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_STest {

    @Test
    public void testAddPermanentNonReferenceableClass() {
        // Arrange: create a builder and a class to register as permanent non‑referenceable
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> permanentClass = String.class;   // any concrete class works

        // Act: add the class and build the ReadOptions instance
        builder.addPermanentNonReferenceableClass(permanentClass);
        ReadOptions options = builder.build();

        // Assert: the class is now recognised as permanent non‑referenceable
        assertTrue("String should be marked as permanent non‑referenceable",
                options.getPermanentNonReferenceableClasses().contains(permanentClass));

        // Also verify that a class not added is not marked as permanent non‑referenceable
        assertFalse("Integer should NOT be marked as permanent non‑referenceable",
                options.getPermanentNonReferenceableClasses().contains(Integer.class));
    }
}
