package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code JsonIo.toJson(OutputStream, Object, WriteOptions)} overload.
 */
public class JsonIo_toJson_2_SUTest {

    @Test
    public void testToJson() throws Exception {
        // Arrange – a simple map that will be serialized
        Map<String, Object> data = new HashMap<>();
        data.put("number", 42);
        data.put("flag", true);
        data.put("text", "hello");

        // WriteOptions: pretty‑print the JSON and *do not* close the stream after writing
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)
                .closeStream(false)
                .build();

        // Use a Mockito spy so we can verify that close() is never called
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        OutputStream out = Mockito.spy(realOut);

        // Act – serialize the map to the spied OutputStream
        JsonIo.toJson(out, data, options);

        // Assert – the JSON is pretty‑printed (contains newlines and indentation)
        String json = realOut.toString("UTF-8");
        assertTrue("JSON should contain a newline for pretty printing", json.contains("\n"));
        assertTrue("JSON should contain indentation (two spaces) for pretty printing", json.contains("  "));

        // Assert – the stream has NOT been closed (close() was never invoked)
        Mockito.verify(out, Mockito.never()).close();

        // Additional sanity check – we can still write to the stream after toJson()
        out.write('X'); // should not throw IllegalStateException
        String afterWrite = realOut.toString("UTF-8");
        assertTrue("Stream should still be writable after toJson()", afterWrite.endsWith("X"));
    }
}
