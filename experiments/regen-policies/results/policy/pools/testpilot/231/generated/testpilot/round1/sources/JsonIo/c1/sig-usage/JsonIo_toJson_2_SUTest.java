package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJson_2_SUTest {

    // Simple POJO used for the test
    public static class Sample {
        public long id;
        public String name;

        public Sample(long id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    @Test
    public void testToJson() throws IOException {
        // Arrange – create a sample object and configure WriteOptions
        Sample sample = new Sample(123L, "test");
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)          // enable pretty‑print so we can see line breaks
                .writeLongsAsStrings(true)  // force long values to be written as JSON strings
                .closeStream(false)         // keep the stream open after writing
                .build();

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Act – write the object to the stream
        JsonIo.toJson(out, sample, options);

        // Verify the JSON that was written
        String json = out.toString(StandardCharsets.UTF_8.name());

        // The JSON should contain the class metadata, the long as a quoted string, and the name field.
        assertThat(json, allOf(
                containsString("\"id\":\"123\""),          // long written as a string
                containsString("\"name\":\"test\""),      // normal string field
                containsString("@type")                  // JsonIo includes type metadata by default
        ));

        // The output should be pretty‑printed (i.e., contain line breaks and indentation)
        assertThat(json, containsString("\n"));
        assertThat(json, containsString("  "));

        // Ensure the stream is still open by writing additional data after the call
        out.write("\nEXTRA".getBytes(StandardCharsets.UTF_8));
        String finalContent = out.toString(StandardCharsets.UTF_8.name());

        // The extra data must be present after the JSON
        assertThat(finalContent, endsWith("EXTRA"));
    }
}
