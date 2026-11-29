package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_13_SUTest {

    // Simple POJO used for deserialization
    public static class TestBean {
        public String name;
        public String secret; // this field will be filtered out
    }

    @Test
    public void testAddFieldFilter() throws Exception {
        // JSON containing both fields
        String json = "{\"name\":\"Alice\",\"secret\":\"top‑secret\"}";

        // Create a filter that excludes the field named "secret"
        FieldFilter excludeSecret = new FieldFilter() {
            @Override
            public boolean shouldExclude(Field field) {
                return "secret".equals(field.getName());
            }
        };

        // Build read options with the custom filter
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addFieldFilter(excludeSecret);

        // Perform deserialization using the built options
        TestBean bean = (TestBean) JsonIo.read(json, builder.build());

        // Verify that the non‑filtered field is populated
        assertEquals("Alice", bean.name);
        // Verify that the filtered field remains at its default value (null)
        assertNull("Field 'secret' should have been excluded by the filter", bean.secret);
    }
}
