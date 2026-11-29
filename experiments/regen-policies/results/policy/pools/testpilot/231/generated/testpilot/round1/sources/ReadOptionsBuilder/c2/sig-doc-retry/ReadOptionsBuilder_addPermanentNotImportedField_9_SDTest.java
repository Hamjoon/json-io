package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotImportedField_9_SDTest {

    /** Simple POJO used for the test. */
    public static class TestClass {
        public int value;
        public String ignoredField;
    }

    @Test
    public void testAddPermanentNotImportedField() {
        // Register a permanent not‑imported field for TestClass
        ReadOptionsBuilder.addPermanentNotImportedField(TestClass.class, "ignoredField");

        // Build the ReadOptions that will be used for deserialization
        ReadOptions options = new ReadOptionsBuilder().build();

        // JSON that contains both the allowed field (value) and the excluded field (ignoredField)
        String json = "{\"@type\":\"" + TestClass.class.getName() + "\",\"value\":42,\"ignoredField\":\"shouldBeIgnored\"}";

        // Deserialize using the options that contain the permanent exclusion
        JsonReader reader = new JsonReader(options);
        Object obj = reader.read(json);
        assertTrue("Deserialized object should be an instance of TestClass", obj instanceof TestClass);
        TestClass result = (TestClass) obj;

        // Verify that the allowed field is populated
        assertEquals("The 'value' field should be set from JSON", 42, result.value);

        // Verify that the excluded field is NOT populated (remains null)
        assertNull("The 'ignoredField' should be ignored and remain null", result.ignoredField);
    }
}
