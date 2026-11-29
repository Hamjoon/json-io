package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentExcludedField_4_SDTest {

    // Simple POJO used for the test
    public static class TestBean {
        public String included = "keep me";
        public String excluded = "drop me";
    }

    @Test
    public void testAddPermanentExcludedField() {
        // Register a permanent excluded field for TestBean
        WriteOptionsBuilder.addPermanentExcludedField(TestBean.class, "excluded");

        // Build a fresh WriteOptions instance – it should contain the permanent exclusion
        WriteOptions options = new WriteOptionsBuilder().build();

        // Serialize a bean with the options
        TestBean bean = new TestBean();
        String json = JsonWriter.objectToJson(bean, options);

        // The JSON should contain the included field
        assertTrue("JSON should contain included field", json.contains("\"included\""));
        // The JSON should not contain the excluded field
        assertFalse("JSON should not contain excluded field", json.contains("\"excluded\""));
    }
}
