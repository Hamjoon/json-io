package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJson_1_SDUTest {

    // Simple POJO used for serialization tests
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
        // Arrange – create a sample object
        Sample sample = new Sample(123L, "Test");

        // Act – serialize with pretty‑print and long‑as‑string options
        WriteOptions prettyOptions = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .build();
        String prettyJson = JsonIo.toJson(sample, prettyOptions);

        // Assert – pretty JSON should contain newlines and the long value as a quoted string
        assertThat(prettyJson, containsString("\n"));                     // pretty‑print adds line breaks
        assertThat(prettyJson, containsString("\"id\":\"123\""));        // long written as string (no spaces around colon)
        assertThat(prettyJson, containsString("\"name\":\"Test\""));    // normal field (no spaces around colon)

        // Act – serialize with default options (no pretty‑print, long as number)
        String compactJson = JsonIo.toJson(sample, null);

        // Assert – compact JSON should be a single line and the long should be numeric
        assertThat(compactJson, not(containsString("\n")));               // no line breaks
        assertThat(compactJson, containsString("\"id\":123"));           // long written as number
        assertThat(compactJson, containsString("\"name\":\"Test\""));    // normal field
    }
}
