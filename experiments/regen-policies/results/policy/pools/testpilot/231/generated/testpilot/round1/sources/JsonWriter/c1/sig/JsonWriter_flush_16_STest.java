package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link JsonWriter#flush()} method.
 */
public class JsonWriter_flush_16_STest {

    @Test
    public void testFlush() throws Exception {
        // Arrange: a StringWriter wrapped in a Mockito spy so we can verify flush() calls.
        StringWriter backing = new StringWriter();
        Writer spyWriter = Mockito.spy(backing);
        JsonWriter jsonWriter = new JsonWriter(spyWriter);

        // Act: write a simple value – this should not trigger a flush on the underlying writer.
        jsonWriter.write("hello");
        // Verify that flush has not been called yet.
        Mockito.verify(spyWriter, Mockito.never()).flush();

        // Act: explicitly flush the JsonWriter.
        jsonWriter.flush();

        // Assert: the underlying writer's flush() method was invoked.
        Mockito.verify(spyWriter, Mockito.atLeastOnce()).flush();

        // Also assert that the written JSON is correct (a quoted string).
        assertEquals("\"hello\"", backing.toString());
    }
}
