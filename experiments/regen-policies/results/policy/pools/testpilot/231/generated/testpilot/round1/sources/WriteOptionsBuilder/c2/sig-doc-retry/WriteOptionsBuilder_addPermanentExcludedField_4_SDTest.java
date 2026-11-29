package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentExcludedField_4_SDTest {

    // Simple test class with two fields
    public static class TestClass {
        public String secret = "top";
        public String visible = "public";
    }

    @Test
    public void testAddPermanentExcludedField() {
        // Arrange: add a permanent excluded field for TestClass.secret
        WriteOptionsBuilder.addPermanentExcludedField(TestClass.class, "secret");

        // Act: build a fresh WriteOptions instance
        WriteOptions options = new WriteOptionsBuilder().build();

        // Serialize an instance of TestClass using the options that contain the permanent filter
        TestClass instance = new TestClass();
        String json = JsonWriter.objectToJson(instance, options);

        // Assert: the JSON must not contain the permanently excluded field
        assertFalse("The 'secret' field should be excluded from the JSON output",
                json.contains("\"secret\""));

        // Assert: a non‑excluded field must be present in the JSON output
        assertTrue("The 'visible' field should be present in the JSON output",
                json.contains("\"visible\""));
    }
}
