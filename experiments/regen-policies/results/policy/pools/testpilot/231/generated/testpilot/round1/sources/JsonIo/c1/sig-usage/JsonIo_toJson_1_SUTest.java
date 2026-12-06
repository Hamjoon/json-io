package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJson_1_SUTest {

    // Simple POJO used for serialization tests
    public static class Sample {
        public int id;
        public String name;
        public long bigNumber;

        public Sample(int id, String name, long bigNumber) {
            this.id = id;
            this.name = name;
            this.bigNumber = bigNumber;
        }
    }

    @Test
    public void testToJson() {
        // Arrange – create a sample object with a long value that can be rendered as a string
        Sample sample = new Sample(42, "foobar", 1234567890123456789L);

        // Act – serialize with pretty‑print and long‑as‑string enabled
        WriteOptions prettyAndStringLongs = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .build();
        String prettyJson = JsonIo.toJson(sample, prettyAndStringLongs);

        // Assert – pretty‑print should contain line breaks and indentation
        assertThat(prettyJson, containsString("\n"));
        assertThat(prettyJson, containsString("  ")); // at least two spaces of indentation

        // Assert – the long value must be quoted (i.e., rendered as a JSON string)
        assertThat(prettyJson, containsString("\"bigNumber\":\"1234567890123456789\""));

        // Act – serialize with default options (no pretty‑print, longs as numbers)
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        String compactJson = JsonIo.toJson(sample, defaultOptions);

        // Assert – compact JSON should not contain line breaks or indentation
        assertThat(compactJson, not(containsString("\n")));
        assertThat(compactJson, not(containsString("  ")));

        // Assert – the long value must appear as a numeric literal (no surrounding quotes)
        assertThat(compactJson, containsString("\"bigNumber\":1234567890123456789"));
        assertThat(compactJson, not(containsString("\"bigNumber\":\"1234567890123456789\"")));
    }
}
