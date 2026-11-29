package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link JsonWriter#flush()} method.
 */
public class JsonWriter_flush_16_STest {

    @Test
    public void testFlush() throws Exception {
        // Arrange: a ByteArrayOutputStream wrapped in a Mockito spy so we can verify flush() calls.
        ByteArrayOutputStream backing = new ByteArrayOutputStream();
        OutputStream spyOut = Mockito.spy(backing);
        JsonWriter jsonWriter = new JsonWriter(spyOut);

        // Act: write a simple value – this should not trigger a flush on the underlying stream.
        jsonWriter.write("hello");
        // Verify that flush has not been called yet.
        Mockito.verify(spyOut, Mockito.never()).flush();

        // Act: explicitly flush the JsonWriter.
        jsonWriter.flush();

        // Assert: the underlying stream's flush() method was invoked.
        Mockito.verify(spyOut, Mockito.atLeastOnce()).flush();

        // Also assert that the written JSON is correct (a quoted string).
        String result = new String(backing.toByteArray(), StandardCharsets.UTF_8);
        assertEquals("\"hello\"", result);
    }
}
