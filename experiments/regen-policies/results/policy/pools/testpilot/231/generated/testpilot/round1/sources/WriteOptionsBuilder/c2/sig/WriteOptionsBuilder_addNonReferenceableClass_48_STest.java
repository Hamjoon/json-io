package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonReferenceableClass_48_STest {

    // Simple class used for testing
    private static class DummyClass {}

    @Test
    public void testAddNonReferenceableClass() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // Act: add DummyClass as a non‑referenceable class and build the options
        builder.addNonReferenceableClass(DummyClass.class);
        WriteOptions options = builder.build();

        // Assert: the resulting WriteOptions must contain DummyClass in its non‑referenceable set
        assertNotNull("WriteOptions should not be null", options);
        assertTrue("Non‑referenceable classes should contain DummyClass",
                options.getNonReferenceableClasses().contains(DummyClass.class));
    }
}
