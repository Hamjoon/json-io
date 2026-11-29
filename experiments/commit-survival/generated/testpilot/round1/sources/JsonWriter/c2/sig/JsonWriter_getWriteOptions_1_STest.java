package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_getWriteOptions_1_STest {

    @Test
    public void testGetWriteOptions() {
        // Arrange – create a JsonWriter with a simple StringWriter backing store
        StringWriter backing = new StringWriter();
        JsonWriter writer = new JsonWriter(backing);

        // Act – obtain the WriteOptions instance from the writer
        JsonWriter.WriteOptions options = writer.getWriteOptions();

        // Assert – the options object must be non‑null and of the correct type
        assertNotNull("WriteOptions should not be null", options);
        assertTrue("WriteOptions should be an instance of JsonWriter.WriteOptions",
                options instanceof JsonWriter.WriteOptions);

        // The default for writeRoot is true (as defined by the library). Verify the default.
        assertTrue("Default writeRoot should be true", options.isWriteRoot());

        // Change a property via the returned options and verify the writer reflects the change.
        options.setWriteRoot(false);
        assertFalse("After mutation, writeRoot should be false", writer.getWriteOptions().isWriteRoot());
    }
}
