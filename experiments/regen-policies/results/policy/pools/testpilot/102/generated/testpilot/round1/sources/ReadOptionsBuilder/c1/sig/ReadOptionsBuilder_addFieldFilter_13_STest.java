package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_13_STest {

    // Simple POJO used for deserialization
    public static class SimpleBean {
        public int a;
        public int b;
    }

    @Test
    public void testAddFieldFilter() {
        // Create a FieldFilter that excludes the field named "a"
        FieldFilter filter = new FieldFilter() {
            @Override
            public boolean include(Object target, java.lang.reflect.Field field) {
                // Return false for field "a" to filter it out, true for everything else
                return !"a".equals(field.getName());
            }
        };

        // Build ReadOptions with the custom filter
        ReadOptions options = new ReadOptionsBuilder()
                .addFieldFilter(filter)
                .build();

        // JSON containing both fields
        String json = "{\"a\":5,\"b\":10}";

        // Deserialize using the options that contain the filter
        SimpleBean bean = JsonIo.deserialize(json, SimpleBean.class, options);

        // Verify that field "a" was filtered out (remains default 0) and "b" was set correctly
        assertEquals("Field 'a' should be filtered out and remain default 0", 0, bean.a);
        assertEquals("Field 'b' should be deserialized normally", 10, bean.b);
    }
}
