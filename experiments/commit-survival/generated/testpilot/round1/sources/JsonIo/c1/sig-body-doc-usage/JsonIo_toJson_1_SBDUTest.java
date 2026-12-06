package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toJson_1_SBDUTest {

    /** Simple POJO used for serialization tests. */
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
        // Arrange – create a sample object and configure WriteOptions to write longs as strings
        Sample sample = new Sample(1, "test", 1234567890123456789L);
        WriteOptions options = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)   // force long values to be quoted strings
                .build();

        // Act – serialize the object
        String json = JsonIo.toJson(sample, options);

        // Assert – basic sanity checks on the produced JSON
        assertNotNull("Resulting JSON should not be null", json);
        assertTrue("JSON should start with an opening brace", json.trim().startsWith("{"));
        assertTrue("JSON should end with a closing brace", json.trim().endsWith("}"));

        // Verify that primitive fields are rendered correctly
        assertTrue("JSON should contain the integer field", json.contains("\"id\":1"));
        assertTrue("JSON should contain the string field", json.contains("\"name\":\"test\""));

        // Verify that the long field is rendered as a quoted string, not as a number
        assertTrue("Long field should be quoted as a string",
                json.contains("\"bigNumber\":\"1234567890123456789\""));
        assertFalse("Long field must not appear as a numeric value",
                json.contains("\"bigNumber\":1234567890123456789"));
    }
}
