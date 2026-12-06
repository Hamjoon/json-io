package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJson_2_SUTest {

    // simple POJO used for serialization
    public static class Sample {
        public long id = 123L;
        public String name = "test";
    }

    @Test
    public void testToJson() throws Exception {
        // Arrange – create a sample object and configure WriteOptions
        Sample sample = new Sample();
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)          // enable pretty‑print (adds new‑lines & indentation)
                .writeLongsAsStrings(true)  // long values should be emitted as JSON strings
                .closeStream(false)         // the method must NOT close the supplied stream
                .build();

        // Use a Mockito spy so we can verify that close() is never called
        OutputStream spyOut = Mockito.spy(new ByteArrayOutputStream());

        // Act – serialize the object to the spied OutputStream
        JsonIo.toJson(spyOut, sample, options);

        // Assert – capture the JSON text
        String json = spyOut.toString();
        // 1. Long values must be quoted because of writeLongsAsStrings(true)
        assertThat(json, containsString("\"id\":\"123\""));
        // 2. Pretty‑print must have produced at least one newline character
        assertThat(json, containsString("\n"));
        // 3. The stream must not have been closed by JsonIo
        Mockito.verify(spyOut, Mockito.never()).close();

        // Additional sanity check – we can still write to the stream after toJson()
        // (if the stream had been closed an IOException would be thrown)
        spyOut.write('x');
        // Ensure the extra byte is present in the output
        String jsonAfterWrite = spyOut.toString();
        assertThat(jsonAfterWrite, endsWith("x"));
    }
}
