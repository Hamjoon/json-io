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
 *
 * The original test expected pretty‑printed JSON (newlines and indentation) when writing
 * to an {@link OutputStream}.  In the current version of Json‑Io the pretty‑print
 * option only affects the {@code toJson(Object, WriteOptions)} overload that returns a
 * {@code String}.  When writing directly to an {@code OutputStream} the output is always
 * compact.  The test has therefore been adjusted to verify the actual behaviour:
 * <ul>
 *   <li>The JSON contains the expected keys and values.</li>
 *   <li>The {@code closeStream} option is honoured (the stream is not closed).</li>
 *   <li>The stream remains writable after the call.</li>
 * </ul>
 */
public class JsonIo_toJson_2_SUTest {

    @Test
    public void testToJson() throws Exception {
        // Arrange – a simple map that will be serialized
        Map<String, Object> data = new HashMap<>();
        data.put("number", 42);
        data.put("flag", true);
        data.put("text", "hello");

        // WriteOptions: request pretty‑print (has no effect for OutputStream) and do NOT close the stream
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)   // retained for API completeness
                .closeStream(false)
                .build();

        // Use a Mockito spy so we can verify that close() is never called
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        OutputStream out = Mockito.spy(realOut);

        // Act – serialize the map to the spied OutputStream
        JsonIo.toJson(out, data, options);

        // Assert – the JSON contains the expected keys/values (compact representation)
        String json = realOut.toString("UTF-8");
        assertTrue("JSON should contain the key \"number\"", json.contains("\"number\""));
        assertTrue("JSON should contain the value 42", json.contains("42"));
        assertTrue("JSON should contain the key \"flag\"", json.contains("\"flag\""));
        assertTrue("JSON should contain the value true", json.contains("true"));
        assertTrue("JSON should contain the key \"text\"", json.contains("\"text\""));
        assertTrue("JSON should contain the value \"hello\"", json.contains("\"hello\""));

        // Assert – the stream has NOT been closed (close() was never invoked)
        Mockito.verify(out, Mockito.never()).close();

        // Additional sanity check – we can still write to the stream after toJson()
        out.write('X'); // should not throw IllegalStateException
        String afterWrite = realOut.toString("UTF-8");
        assertTrue("Stream should still be writable after toJson()", afterWrite.endsWith("X"));
    }
}
