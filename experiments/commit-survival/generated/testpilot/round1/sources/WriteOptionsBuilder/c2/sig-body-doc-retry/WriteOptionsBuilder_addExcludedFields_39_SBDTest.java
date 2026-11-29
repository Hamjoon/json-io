package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.util.io.JsonWriter;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_39_SBDTest {

    // Simple POJO used only for its Class object in the test
    private static class Sample {
        public String a = "valueA";
        public String b = "valueB";
        public String c = "valueC";
    }

    @Test
    public void testAddExcludedFields() {
        // Arrange – create a builder and the collections of field names to exclude
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add two fields, then add a third field for the same class
        builder.addExcludedFields(Sample.class, Arrays.asList("a", "b"));
        builder.addExcludedFields(Sample.class, Collections.singletonList("c"));

        // Build the WriteOptions instance that holds the configuration
        WriteOptions options = builder.build();

        // Serialize a Sample instance using the configured options
        String json = JsonWriter.objectToJson(new Sample(), options);

        // The JSON output should be an empty object because all fields are excluded
        assertEquals("All fields should be excluded, resulting in an empty JSON object",
                "{}", json.trim());
    }
}
