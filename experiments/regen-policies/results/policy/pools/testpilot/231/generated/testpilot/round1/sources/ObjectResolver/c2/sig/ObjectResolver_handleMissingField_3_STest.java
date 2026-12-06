package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class ObjectResolver_handleMissingField_3_STest {

    // Simple POJO used for the test
    public static class Sample {
        public String existing = "original";
    }

    @Test
    public void testHandleMissingField() {
        // Arrange
        ObjectResolver resolver = new ObjectResolver();          // class under test
        JsonObject json = new JsonObject();                      // JSON representation (empty for this test)
        json.put("someKey", "someValue");                        // put an unrelated entry
        Sample sample = new Sample();                            // object that will receive the call

        // Act – invoke the protected method (accessible because the test is in the same package)
        resolver.handleMissingField(json, sample, "missingField");

        // Assert – the call must not modify the existing state of the target object
        assertEquals("original", sample.existing);
        // Also verify that the JSON object is unchanged (the method should not add anything)
        assertFalse(json.containsKey("missingField"));
    }
}
