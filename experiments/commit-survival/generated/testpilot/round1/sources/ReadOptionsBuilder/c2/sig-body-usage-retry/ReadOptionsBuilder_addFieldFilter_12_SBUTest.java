package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_12_SBUTest {

    // Simple POJO used for the test
    public static class TestBean {
        public int a = 5;   // will be filtered out
        public int b = 10;  // will be read normally
    }

    @Test
    public void testAddFieldFilter() {
        // JSON containing both fields
        String json = "{\"a\":123,\"b\":456}";

        // Build ReadOptions with a filter that excludes the field named "a"
        ReadOptions options = new ReadOptionsBuilder()
                .addFieldFilter(new FieldFilter() {
                    @Override
                    public boolean filter(Field field) {
                        // Return true to indicate the field should be excluded
                        return "a".equals(field.getName());
                    }
                })
                .build();   // the current API uses build() instead of create()

        // Read the JSON into a TestBean instance using the options
        TestBean result = JsonReader.read(json, TestBean.class, options);

        // The filtered field should retain its default value (5)
        assertEquals("Field 'a' should be excluded by the filter", 5, result.a);
        // The non‑filtered field should be populated from JSON (456)
        assertEquals("Field 'b' should be read normally", 456, result.b);
    }
}
