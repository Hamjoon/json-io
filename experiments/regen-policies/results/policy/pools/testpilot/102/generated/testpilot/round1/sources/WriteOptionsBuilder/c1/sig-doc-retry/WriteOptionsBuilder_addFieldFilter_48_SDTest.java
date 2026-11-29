package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_SDTest {

    // Simple POJO used for serialization
    public static class Sample {
        public String keep = "keep";
        public String drop = "drop";
    }

    @Test
    public void testAddFieldFilter() {
        // Build a WriteOptionsBuilder and add a FieldFilter that excludes the field named "drop"
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addFieldFilter("excludeDrop",
                (FieldFilter) accessor -> "drop".equals(accessor.getFieldName()));

        // Serialize a Sample instance using the builder's options
        Sample sample = new Sample();
        String json = JsonWriter.objectToJson(sample, builder.build());

        // The JSON must contain the kept field and must NOT contain the dropped field
        assertTrue("JSON should contain the 'keep' field", json.contains("\"keep\""));
        assertFalse("JSON should NOT contain the 'drop' field", json.contains("\"drop\""));
    }
}
