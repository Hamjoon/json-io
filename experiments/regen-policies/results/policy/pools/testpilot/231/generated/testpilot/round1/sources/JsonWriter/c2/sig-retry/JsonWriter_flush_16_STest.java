package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonWriter#flush()}.
 */
public class JsonWriter_flush_16_STest {

    @Test
    public void testFlush() throws Exception {
        // Spy on a ByteArrayOutputStream so we can verify that its flush() method is invoked.
        ByteArrayOutputStream underlying = Mockito.spy(new ByteArrayOutputStream());

        // Create the JsonWriter that buffers output before delegating to the underlying stream.
        JsonWriter writer = new JsonWriter(underlying);

        // Write a simple JSON string value. JsonWriter buffers this output.
        writer.writeStringValue("hello");

        // At this point nothing should have been written to the underlying stream yet.
        assertEquals("Buffered output should not be visible before flush",
                "", new String(underlying.toByteArray(), StandardCharsets.UTF_8));

        // Flush the JsonWriter – this should push the buffered content to the underlying stream
        // and also call the underlying stream's flush() method.
        writer.flush();

        // Verify that the underlying stream's flush() method was indeed called.
        Mockito.verify(underlying).flush();

        // After flushing, the buffered JSON string should now be present in the underlying stream.
        assertEquals("Buffered output should be written after flush",
                "\"hello\"",
                new String(underlying.toByteArray(), StandardCharsets.UTF_8));

        // Additional sanity check: the writer should continue to work after a flush.
        writer.writeStringValue("world");
        writer.flush();
        assertEquals("Writer should continue buffering after a flush",
                "\"hello\"\"world\"",
                new String(underlying.toByteArray(), StandardCharsets.UTF_8));
    }
}
