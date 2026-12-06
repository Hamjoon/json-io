package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_13_STest {

    /** Simple bean used for deserialization tests. */
    public static class TestBean {
        public int value = 0;          // default value is 0
    }

    @Test
    public void testAddFieldFilter() throws Exception {
        // JSON that contains the field we will try to filter out
        String json = "{\"value\":123}";

        // Create a FieldFilter that excludes the field named "value"
        FieldFilter filter = new FieldFilter() {
            @Override
            public boolean filter(Field field) {
                // Return false for the field we want to filter out
                return !"value".equals(field.getName());
            }
        };

        // Build ReadOptions with the filter added
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addFieldFilter(filter);

        // Perform deserialization using the built options
        TestBean bean = (TestBean) JsonReader.read(json, builder.build());

        // Because the "value" field was filtered out, it should retain its default value (0)
        assertEquals("Field 'value' should have been filtered out and remain at its default",
                0, bean.value);
    }
}
