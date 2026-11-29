package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_STest {

    @Test
    public void testAddPermanentNonReferenceableClass() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a known class (String) as a permanent non‑referenceable class
        builder.addPermanentNonReferenceableClass(String.class);

        // Assert: the builder must contain the class we added
        assertNotNull("ReadOptionsBuilder should not be null", builder);
        assertNotNull("Permanent non‑referenceable class set should not be null",
                builder.getPermanentNonReferenceableClasses());
        assertTrue("String.class should be registered as permanent non‑referenceable",
                builder.getPermanentNonReferenceableClasses().contains(String.class));

        // Build the ReadOptions instance (optional – just to ensure build works)
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build", options);
    }
}
