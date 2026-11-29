package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link WriteOptionsBuilder#addExcludedField(Class, String)}.
 *
 * The test verifies that fields added via {@code addExcludedField} are not written to JSON.
 * It no longer relies on internal field names of {@link WriteOptionsBuilder}, making it
 * robust against library implementation changes.
 */
public class WriteOptionsBuilder_addExcludedField_38_STest {

    /** Simple POJO used for the test */
    public static class Sample {
        public int a;
        public int b;
        public int c;
    }

    @Test
    public void testAddExcludedField() {
        // Arrange – create a builder and declare fields to exclude
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedField(Sample.class, "a");
        builder.addExcludedField(Sample.class, "b");
        // Adding the same field again must be a no‑op (no duplicate handling required for the test)
        builder.addExcludedField(Sample.class, "a");

        // Build the WriteOptions that will be used by JsonWriter
        WriteOptions options = builder.build();

        // Create a sample instance with distinct values
        Sample sample = new Sample();
        sample.a = 10;
        sample.b = 20;
        sample.c = 30;

        // Act – serialize the object to JSON using the configured options
        String json = JsonWriter.objectToJson(sample, options);

        // Assert – the JSON must not contain the excluded fields but must contain the others
        assertFalse("JSON should not contain field 'a'", json.contains("\"a\""));
        assertFalse("JSON should not contain field 'b'", json.contains("\"b\""));
        assertTrue("JSON should contain field 'c'", json.contains("\"c\""));
    }
}
