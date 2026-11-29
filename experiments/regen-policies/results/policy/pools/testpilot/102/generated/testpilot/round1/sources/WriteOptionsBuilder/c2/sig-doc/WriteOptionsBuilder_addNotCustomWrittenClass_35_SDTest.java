package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNotCustomWrittenClass_35_SDTest {

    // Simple dummy class used for testing
    private static class DummyClass {}

    @Test
    public void testAddNotCustomWrittenClass() {
        // Create a builder instance
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // Verify that the method returns the same builder (fluent API)
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(DummyClass.class);
        assertSame("addNotCustomWrittenClass should return the same builder for chaining", builder, returned);

        // Build the options and inspect the internal not‑custom‑written‑class set
        WriteOptions options = builder.build();

        // The set must contain the class we added
        assertNotNull("WriteOptions should not be null", options);
        assertNotNull("Not‑custom written class set should be initialized", options.getNotCustomWrittenClasses());
        assertTrue("The not‑custom written class set must contain DummyClass",
                options.getNotCustomWrittenClasses().contains(DummyClass.class));
    }
}
