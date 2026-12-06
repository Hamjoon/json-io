package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedField_40_STest {

    // Simple POJO used for the test
    public static class Sample {
        public String secret;
        public String visible;
    }

    @Test
    public void testAddExcludedField() {
        // Build options with an excluded field
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedField(Sample.class, "secret");
        WriteOptions options = builder.build();

        // Create a sample instance
        Sample sample = new Sample();
        sample.secret = "top‑secret";
        sample.visible = "public";

        // Serialize using the options that exclude the "secret" field
        String json = JsonWriter.objectToJson(sample, options);

        // The JSON must contain the visible field and must NOT contain the secret field
        assertTrue("The JSON should contain the 'visible' field", json.contains("\"visible\""));
        assertFalse("The JSON should NOT contain the 'secret' field", json.contains("\"secret\""));
    }
}
