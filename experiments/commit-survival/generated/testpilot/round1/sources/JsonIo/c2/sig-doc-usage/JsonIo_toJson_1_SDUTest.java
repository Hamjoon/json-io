package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJson_1_SDUTest {

    // Simple POJO used for serialization testing
    public static class Sample {
        public long id;
        public String name;

        public Sample(long id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    @Test
    public void testToJson() {
        // Arrange: create a sample object and configure WriteOptions
        Sample sample = new Sample(123L, "test");
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)          // enable pretty‑printing (adds newlines/indent)
                .writeLongsAsStrings(true) // force longs to be emitted as JSON strings
                .build();

        // Act: serialize the object
        String json = JsonIo.toJson(sample, options);

        // Assert: the JSON should contain the long value as a quoted string
        assertThat("Long value should be quoted as a string", json, containsString("\"123\""));
        // Assert: pretty‑print should introduce at least one newline character
        assertThat("Pretty‑print should produce newlines", json, containsString("\n"));
        // Additional structural check: the JSON should be a valid object with the expected fields
        assertThat(json, allOf(
                containsString("\"id\""),
                containsString("\"name\""),
                containsString("\"test\"")
        ));
    }
}
