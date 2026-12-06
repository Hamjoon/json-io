package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedField_40_STest {

    /** Simple POJO used for serialization testing. */
    public static class Sample {
        public String visible = "visible";
        public String secret = "secret";
    }

    @Test
    public void testAddExcludedField() {
        // Build WriteOptions that exclude the field "secret" from Sample.class
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder()
                .addExcludedField(Sample.class, "secret");
        WriteOptions options = builder.build();

        // Serialize an instance of Sample using the configured options
        Sample instance = new Sample();
        String json = JsonWriter.objectToJson(instance, options);

        // The JSON must contain the allowed field and must NOT contain the excluded one
        assertTrue("JSON should contain the visible field", json.contains("\"visible\""));
        assertFalse("JSON must NOT contain the excluded field 'secret'", json.contains("\"secret\""));
    }
}
