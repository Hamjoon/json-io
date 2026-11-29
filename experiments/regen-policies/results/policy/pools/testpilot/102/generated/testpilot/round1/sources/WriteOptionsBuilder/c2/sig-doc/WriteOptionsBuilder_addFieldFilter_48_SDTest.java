package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addFieldFilter_48_SDTest {

    /** Simple POJO used for serialization */
    public static class Sample {
        public int a = 1;
        public int b = 2;
    }

    @Test
    public void testAddFieldFilter() {
        // Build a WriteOptionsBuilder and add a FieldFilter that excludes field "a"
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        FieldFilter excludeA = new FieldFilter() {
            @Override
            public boolean filter(Accessor accessor) {
                // Return true to *exclude* the field from serialization
                return "a".equals(accessor.getName());
            }
        };

        builder.addFieldFilter("excludeA", excludeA);

        // Serialize a Sample instance using the builder‑derived WriteOptions
        Sample sample = new Sample();
        String json = JsonWriter.write(sample, builder.build());

        // The JSON must contain field "b" but must NOT contain field "a"
        assertThat("JSON should contain field b", json, containsString("\"b\":2"));
        assertThat("JSON should NOT contain field a", json, not(containsString("\"a\":1")));
    }
}
