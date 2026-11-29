package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toJson_1_SDUTest {

    /** Simple POJO used for serialization tests. */
    public static class Sample {
        public int id;
        public long bigNumber;
        public String name;

        public Sample(int id, long bigNumber, String name) {
            this.id = id;
            this.bigNumber = bigNumber;
            this.name = name;
        }
    }

    @Test
    public void testToJson() {
        // -----------------------------------------------------------------
        // 1) Default options (null) – long should be rendered as a JSON number
        // -----------------------------------------------------------------
        Sample defaultSample = new Sample(1, 1234567890123L, "default");
        String defaultJson = JsonIo.toJson(defaultSample, null);

        // The JSON string must contain the numeric representation of the long field
        assertTrue("Default JSON should contain numeric long value",
                defaultJson.contains("\"bigNumber\":1234567890123"));

        // -----------------------------------------------------------------
        // 2) Custom WriteOptions – prettyPrint + writeLongsAsStrings
        // -----------------------------------------------------------------
        WriteOptions opts = new WriteOptionsBuilder()
                .prettyPrint(true)          // enable pretty‑print (newlines & indentation)
                .writeLongsAsStrings(true) // force longs to be quoted as strings
                .build();

        Sample prettySample = new Sample(2, 9876543210987L, "pretty");
        String prettyJson = JsonIo.toJson(prettySample, opts);

        // Verify that the long value is quoted as a JSON string
        assertTrue("Pretty JSON should contain long value as a quoted string",
                prettyJson.contains("\"bigNumber\":\"9876543210987\""));

        // Verify that pretty‑print produced at least one newline character
        assertTrue("Pretty JSON should contain newline characters for formatting",
                prettyJson.contains("\n"));

        // Verify that the output still represents a valid JSON object (starts/ends with braces)
        assertTrue("Pretty JSON should start with '{'", prettyJson.trim().startsWith("{"));
        assertTrue("Pretty JSON should end with '}'", prettyJson.trim().endsWith("}"));
    }
}
