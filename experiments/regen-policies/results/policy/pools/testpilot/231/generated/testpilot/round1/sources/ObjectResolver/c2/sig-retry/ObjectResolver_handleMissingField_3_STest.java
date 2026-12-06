package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class ObjectResolver_handleMissingField_3_STest {

    // Simple POJO used for the test
    public static class Sample {
        public String existing = "original";
    }

    @Test
    public void testHandleMissingField() {
        // Arrange – create the dependencies required by ObjectResolver's constructor
        ReadOptions readOptions = new ReadOptions();          // default read options
        ReferenceTracker referenceTracker = new ReferenceTracker(); // default reference tracker
        Converter converter = new Converter();                // default converter

        // ObjectResolver under test
        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);

        // JSON representation (empty for this test except for an unrelated entry)
        JsonObject json = new JsonObject();
        json.put("someKey", "someValue");                     // unrelated entry

        // Object that will receive the call
        Sample sample = new Sample();

        // Act – invoke the protected method (accessible because the test is in the same package)
        resolver.handleMissingField(json, sample, "missingField");

        // Assert – the call must not modify the existing state of the target object
        assertEquals("original", sample.existing);
        // Also verify that the JSON object is unchanged (the method should not add anything)
        assertFalse(json.containsKey("missingField"));
    }
}
