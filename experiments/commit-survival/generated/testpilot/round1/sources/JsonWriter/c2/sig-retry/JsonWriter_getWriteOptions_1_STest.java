package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;

import static org.junit.Assert.*;

public class JsonWriter_getWriteOptions_1_STest {

    @Test
    public void testGetWriteOptions() {
        // Arrange – create a JsonWriter with a simple ByteArrayOutputStream backing store
        ByteArrayOutputStream backing = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(backing);

        // Act – obtain the Options instance from the writer
        JsonWriter.Options options = writer.getWriteOptions();

        // Assert – the options object must be non‑null
        assertNotNull("Options should not be null", options);

        // The default for writeRoot is true (as defined by the library). Verify the default.
        assertTrue("Default writeRoot should be true", options.isWriteRoot());

        // Change a property via the returned options and verify the writer reflects the change.
        options.setWriteRoot(false);
        assertFalse("After mutation, writeRoot should be false",
                writer.getWriteOptions().isWriteRoot());
    }
}
