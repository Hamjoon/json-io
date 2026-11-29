package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonIo#toJson(Object, WriteOptions)}.
 */
public class JsonIo_toJson_1_SUTest {

    /** Simple POJO used for JSON serialization tests. */
    public static class Sample {
        public String name;
        public long count;

        public Sample(String name, long count) {
            this.name = name;
            this.count = count;
        }
    }

    @Test
    public void testToJson() {
        // Arrange – create a sample object with a long value that we will serialize.
        Sample sample = new Sample("test", 1234567890123L);

        // Act – serialize with WriteOptions that force longs to be written as JSON strings.
        WriteOptions writeLongsAsStrings = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();
        String jsonWithLongsAsStrings = JsonIo.toJson(sample, writeLongsAsStrings);

        // Assert – the long value must appear quoted, i.e. as a JSON string.
        assertThat("Long values should be quoted when writeLongsAsStrings is true",
                jsonWithLongsAsStrings, Matchers.containsString("\"1234567890123\""));
        // The regular string field must still be serialized correctly.
        assertThat(jsonWithLongsAsStrings, Matchers.containsString("\"name\":\"test\""));

        // Act – serialize the same object with default options (no long‑as‑string conversion).
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        String jsonDefault = JsonIo.toJson(sample, defaultOptions);

        // Assert – the long value must appear as a numeric literal, not quoted.
        assertThat("Long values should be numeric when writeLongsAsStrings is false",
                jsonDefault, Matchers.not(Matchers.containsString("\"1234567890123\"")));
        assertThat(jsonDefault, Matchers.containsString("1234567890123"));
        // The name field should still be present.
        assertThat(jsonDefault, Matchers.containsString("\"name\":\"test\""));
    }
}
