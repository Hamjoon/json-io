package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonReader;
import com.cedarsoftware.util.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotImportedField_9_SDTest {

    // Simple POJO used for the test
    public static class TestClass {
        public String secret;   // field that should be excluded
        public String other;    // field that should be imported
    }

    @Test
    public void testAddPermanentNotImportedField() {
        // Build ReadOptions with a permanent not‑imported field
        ReadOptions options = ReadOptionsBuilder.builder()
                .addPermanentNotImportedField(TestClass.class, "secret")
                .build();

        // JSON containing both fields; the "secret" field should be ignored during import
        String json = "{\"@type\":\"" + TestClass.class.getName() + "\",\"secret\":\"hidden\",\"other\":\"visible\"}";

        // Deserialize using the configured options
        Object result = JsonReader.jsonToJava(json, options);
        assertTrue("Result should be an instance of TestClass", result instanceof TestClass);
        TestClass obj = (TestClass) result;

        // Verify that the permanent not‑imported field was not set (remains null)
        assertNull("The 'secret' field should not be imported and remain null", obj.secret);
        // Verify that other fields are imported normally
        assertEquals("The 'other' field should be imported correctly", "visible", obj.other);
    }
}
