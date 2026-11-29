package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_STest {

    @Test
    public void testAddPermanentNonReferenceableClass() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a known class (String) as a permanent non‑referenceable class
        builder.addPermanentNonReferenceableClass(String.class);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the options must contain the class we added
        assertNotNull("ReadOptions should not be null", options);
        assertNotNull("Permanent non‑referenceable class set should not be null",
                options.getPermanentNonReferenceableClasses());
        assertTrue("String.class should be registered as permanent non‑referenceable",
                options.getPermanentNonReferenceableClasses().contains(String.class));
    }
}
