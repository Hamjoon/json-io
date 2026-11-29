package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.StringWriter;

/**
 * Tests for {@link JsonWriter#flush()}.
 */
public class JsonWriter_flush_16_STest {

    @Test
    public void testFlush() throws Exception {
        // Spy on a StringWriter so we can verify that its flush() method is invoked.
        StringWriter underlying = Mockito.spy(new StringWriter());

        // Create the JsonWriter that buffers output before delegating to the underlying writer.
        JsonWriter writer = new JsonWriter(underlying);

        // Write a simple JSON string value. JsonWriter buffers this output.
        writer.writeString("hello");

        // At this point nothing should have been written to the underlying writer yet.
        assertEquals("Buffered output should not be visible before flush", "", underlying.toString());

        // Flush the JsonWriter – this should push the buffered content to the underlying writer
        // and also call the underlying writer's flush() method.
        writer.flush();

        // Verify that the underlying writer's flush() method was indeed called.
        Mockito.verify(underlying).flush();

        // After flushing, the buffered JSON string should now be present in the underlying writer.
        assertEquals("Buffered output should be written after flush", "\"hello\"", underlying.toString());

        // Additional sanity check: the writer should continue to work after a flush.
        writer.writeString("world");
        writer.flush();
        assertEquals("Writer should continue buffering after a flush", "\"hello\"\"world\"", underlying.toString());
    }
}
