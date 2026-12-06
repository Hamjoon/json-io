package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;

/**
 * Tests for {@link JsonIo#toJson(Object, WriteOptions)}.
 */
public class JsonIo_toJson_1_SUTest {

    /** Simple POJO used for serialization tests. */
    static class Sample {
        public long id = 1234567890123L;
        public String name = "Test";
        public String ignored = "ignore me";
    }

    @Test
    public void testToJson() {
        Sample sample = new Sample();

        // Configure WriteOptions: pretty‑print, write longs as strings, and include only selected fields.
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                // The current WriteOptionsBuilder API expects a collection for the fields to include.
                .includeFields(Sample.class, Arrays.asList("id", "name"))
                .build();

        // Perform serialization.
        String json = JsonIo.toJson(sample, options);

        // Verify pretty‑print produced line breaks.
        assertThat(json, Matchers.containsString("\n"));

        // Verify the long value is emitted as a JSON string (quoted).
        assertThat(json, Matchers.containsString("\"id\":\"1234567890123\""));

        // Verify the included fields are present.
        assertThat(json, Matchers.containsString("\"name\":\"Test\""));

        // Verify the excluded field is not present.
        assertThat(json, Matchers.not(Matchers.containsString("ignored")));
    }
}
