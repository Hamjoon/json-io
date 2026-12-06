package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentExcludedField_4_SDTest {

    // Simple POJO used for the test
    public static class Dummy {
        public String secret = "topSecret";
        public String visible = "publicInfo";
    }

    @Test
    public void testAddPermanentExcludedField() {
        // Ensure the permanent exclusion list is clean for this test run
        // (the library does not expose a clear method, so we rely on the test isolation
        //  provided by the execution environment).

        // Add a permanent excluded field for Dummy.secret
        WriteOptionsBuilder.addPermanentExcludedField(Dummy.class, "secret");

        // Build a WriteOptions instance – it should incorporate the permanent exclusion
        WriteOptions options = WriteOptionsBuilder.builder().build();

        // Serialize a Dummy instance using the options that contain the permanent exclusion
        Dummy instance = new Dummy();
        String json = JsonWriter.objectToJson(instance, options);

        // The JSON must contain the visible field
        assertTrue("JSON should contain the visible field", json.contains("\"visible\""));
        // The JSON must NOT contain the secret field because it was permanently excluded
        assertFalse("JSON should NOT contain the permanently excluded secret field", json.contains("\"secret\""));
    }
}
