package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_skipNullFields_25_SDTest {

    // Simple POJO used for serialization tests
    public static class TestBean {
        public String present;
        public String absent;

        public TestBean(String present, String absent) {
            this.present = present;
            this.absent = absent;
        }
    }

    @Test
    public void testSkipNullFields() throws Exception {
        // Bean with one non‑null field and one null field
        TestBean bean = new TestBean("value", null);

        // 1) skipNullFields(true) – the null field must be omitted from the JSON output
        WriteOptions optsSkip = new WriteOptionsBuilder()
                .skipNullFields(true)
                .build();
        // JsonWriter uses the method `toJson` for serialization with options
        String jsonSkip = JsonWriter.toJson(bean, optsSkip);
        assertNotNull("JSON output should not be null", jsonSkip);
        // The JSON should contain the non‑null field
        assertTrue("JSON should contain the 'present' field", jsonSkip.contains("\"present\""));
        // The JSON must NOT contain the null field name
        assertFalse("JSON should NOT contain the 'absent' field when skipping nulls", jsonSkip.contains("\"absent\""));

        // 2) skipNullFields(false) – the null field must be written as \"field\":null
        WriteOptions optsWrite = new WriteOptionsBuilder()
                .skipNullFields(false)
                .build();
        String jsonWrite = JsonWriter.toJson(bean, optsWrite);
        assertNotNull("JSON output should not be null", jsonWrite);
        // Both fields must be present
        assertTrue("JSON should contain the 'present' field", jsonWrite.contains("\"present\""));
        assertTrue("JSON should contain the 'absent' field when not skipping nulls", jsonWrite.contains("\"absent\""));
        // The null field should be explicitly written as null
        assertTrue("JSON should represent the null value as ':null'", jsonWrite.matches(".*\"absent\"\\s*:\\s*null.*"));
    }
}
