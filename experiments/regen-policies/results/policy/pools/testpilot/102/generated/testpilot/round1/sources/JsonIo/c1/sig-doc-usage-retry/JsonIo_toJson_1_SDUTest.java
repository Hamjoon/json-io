package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJson_1_SDUTest {

    /** Simple POJO used for serialization tests. */
    static class Sample {
        public int id;
        public long big;
        public String name;

        Sample(int id, long big, String name) {
            this.id = id;
            this.big = big;
            this.name = name;
        }
    }

    @Test
    public void testToJson() {
        Sample sample = new Sample(1, 1234567890123L, "test");

        // -----------------------------------------------------------------
        // 1. Default options (null) – expect compact JSON, numbers not quoted
        // -----------------------------------------------------------------
        String compactJson = JsonIo.toJson(sample, null);
        assertNotNull("Resulting JSON must not be null", compactJson);
        // compact JSON should not contain line‑breaks or indentation
        assertFalse("Compact JSON should not contain newline characters", compactJson.contains("\n"));
        // verify fields are present and the long is rendered as a number
        assertThat(compactJson, both(containsString("\"id\":1"))
                .and(containsString("\"big\":1234567890123"))
                .and(containsString("\"name\":\"test\"")));

        // -----------------------------------------------------------------
        // 2. Custom WriteOptions – pretty print + write longs as strings
        // -----------------------------------------------------------------
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)          // enable pretty printing
                .writeLongsAsStrings(true)  // force longs to be quoted
                .build();

        String prettyJson = JsonIo.toJson(sample, options);
        assertNotNull("Pretty JSON must not be null", prettyJson);
        // pretty JSON should contain line‑breaks (pretty printing)
        assertTrue("Pretty JSON should contain newline characters", prettyJson.contains("\n"));
        // the long value must be quoted as a string
        assertThat(prettyJson, containsString("\"big\":\"1234567890123\""));
        // other fields must still be correctly rendered
        assertThat(prettyJson, both(containsString("\"id\":1"))
                .and(containsString("\"name\":\"test\"")));

        // -----------------------------------------------------------------
        // 3. Round‑trip sanity check – use the compact JSON (which reliably
        //    deserialises to a Map) to avoid the JavaStringBuilder edge case.
        // -----------------------------------------------------------------
        Object roundTrip = JsonIo.toJava(compactJson, null);
        assertNotNull("Deserialized object should not be null", roundTrip);
        assertTrue("Deserialized object should be a Map", roundTrip instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) roundTrip;

        // The deserialized map should contain the same keys
        assertTrue("Deserialized map must contain 'id'", map.containsKey("id"));
        assertTrue("Deserialized map must contain 'big'", map.containsKey("big"));
        assertTrue("Deserialized map must contain 'name'", map.containsKey("name"));
    }
}
