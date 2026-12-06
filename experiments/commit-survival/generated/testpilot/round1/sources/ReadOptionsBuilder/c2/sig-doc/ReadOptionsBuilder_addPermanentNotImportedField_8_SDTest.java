package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotImportedField_8_SDTest {

    // Simple POJO used for the test
    public static class TestClass {
        public int value;
        public String secret;   // field we will exclude from import
    }

    @Test
    public void testAddPermanentNotImportedField() {
        // JSON that contains both fields
        String json = "{\"@type\":\"com.cedarsoftware.io.ReadOptionsBuilder_addPermanentNotImportedField_8_SDTest$TestClass\",\"value\":42,\"secret\":\"top‑secret\"}";

        // Build ReadOptions with a permanent not‑imported field
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addPermanentNotImportedField(TestClass.class, "secret");
        ReadOptions options = builder.build();

        // Deserialize using the options
        Object result = JsonIo.read(json, options);
        assertTrue("Result should be an instance of TestClass", result instanceof TestClass);
        TestClass obj = (TestClass) result;

        // Verify that the included field is populated
        assertEquals("value field should be deserialized", 42, obj.value);
        // Verify that the excluded field remains at its default (null)
        assertNull("secret field should NOT be deserialized because it was added as permanent not‑imported", obj.secret);
    }
}
