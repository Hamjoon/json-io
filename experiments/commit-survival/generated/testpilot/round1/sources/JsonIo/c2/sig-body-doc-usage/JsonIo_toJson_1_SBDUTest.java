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
public class JsonIo_toJson_1_SBDUTest {

    /** Simple POJO used for serialization tests. */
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
        // Arrange – create a sample object and configure write options
        Sample sample = new Sample(1234567890123456789L, "test");
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)          // enable pretty‑print (adds newlines/indentation)
                .writeLongsAsStrings(true) // force long values to be emitted as JSON strings
                .build();

        // Act – serialize the object
        String json = JsonIo.toJson(sample, options);

        // Assert – the output should contain the expected pretty‑printed fields
        // 1. The long value must be quoted (as a JSON string)
        assertThat(json, Matchers.containsString("\"id\" : \"1234567890123456789\""));
        // 2. The string field must be present
        assertThat(json, Matchers.containsString("\"name\" : \"test\""));
        // 3. The raw numeric representation must NOT be present
        assertThat(json, Matchers.not(Matchers.containsString(": 1234567890123456789")));
        // 4. Pretty‑print adds at least one newline character
        assertTrue("Expected pretty‑printed JSON to contain a newline", json.contains("\n"));
    }
}
