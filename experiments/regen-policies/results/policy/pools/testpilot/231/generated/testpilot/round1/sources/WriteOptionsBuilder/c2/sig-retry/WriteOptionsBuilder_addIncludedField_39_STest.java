package com.cedarsoftware.io;

import com.cedarsoftware.util.io.WriteOptionsBuilder;
import com.cedarsoftware.util.io.WriteOptions;
import com.cedarsoftware.util.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedField_39_STest {

    // Simple POJO with two public fields
    public static class SimpleBean {
        public int included = 42;
        public int excluded = 99;
    }

    @Test
    public void testAddIncludedField() {
        // Build WriteOptions that includes only the "included" field of SimpleBean
        WriteOptions options = WriteOptionsBuilder.builder()
                .addIncludedField(SimpleBean.class, "included")
                .build();

        // Serialize an instance of SimpleBean
        SimpleBean bean = new SimpleBean();
        String json = JsonWriter.objectToJson(bean, options);

        // The JSON must contain the "included" field and its value
        assertTrue("JSON should contain the included field", json.contains("\"included\":42"));
        // The JSON must NOT contain the "excluded" field
        assertFalse("JSON should not contain the excluded field", json.contains("excluded"));
    }
}
