package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonIo#toJson(OutputStream, Object, WriteOptions)}.
 */
public class JsonIo_toJson_2_SUTest {

    /** Simple POJO used for serialization. */
    public static class Sample {
        public long id = 123L;
        public String name = "test";
    }

    @Test
    public void testToJson() throws Exception {
        // Arrange – create a sample object and configure write options.
        Sample sample = new Sample();
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)          // enable pretty‑print (adds newlines/indentation)
                .writeLongsAsStrings(true) // long values should be emitted as JSON strings
                .closeStream(false)        // the stream must stay open after the call
                .build();

        // Use a spy so we can verify that close() is never invoked.
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        OutputStream out = Mockito.spy(realOut);

        // Act – serialize the object.
        JsonIo.toJson(out, sample, options);

        // Assert – the JSON contains the long value as a quoted string.
        String json = realOut.toString(StandardCharsets.UTF_8.name());
        assertThat("Long value should be written as a JSON string",
                json, Matchers.containsString("\"id\":\"123\""));

        // Assert – pretty‑print adds at least one newline character.
        assertTrue("Pretty‑print should introduce line breaks", json.contains("\n"));

        // Verify that the stream was NOT closed by JsonIo (closeStream = false).
        Mockito.verify(out, Mockito.never()).close();

        // Additional write should succeed, proving the stream is still open.
        out.write('x');
        out.flush();
        String afterWrite = realOut.toString(StandardCharsets.UTF_8.name());
        assertTrue("Stream should still be usable after toJson", afterWrite.endsWith("x"));
    }
}
