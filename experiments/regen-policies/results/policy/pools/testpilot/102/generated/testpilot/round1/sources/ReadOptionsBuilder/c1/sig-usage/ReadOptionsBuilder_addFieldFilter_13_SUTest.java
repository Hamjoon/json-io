package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.util.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_13_SUTest {

    /** Simple POJO used for deserialization */
    public static class TestBean {
        public String name;
        public int value;
    }

    /**
     * Verifies that a {@link FieldFilter} added via {@link ReadOptionsBuilder#addFieldFilter(FieldFilter)}
     * is honoured during deserialization – fields for which the filter returns {@code true}
     * are not populated.
     */
    @Test
    public void testAddFieldFilter() throws Exception {
        // JSON containing both fields
        String json = "{\"name\":\"shouldBeIgnored\",\"value\":42}";

        // FieldFilter that excludes the field named "name"
        FieldFilter excludeNameFilter = new FieldFilter() {
            @Override
            public boolean shouldExclude(Field field) {
                return "name".equals(field.getName());
            }
        };

        // Build ReadOptions with the custom filter
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addFieldFilter(excludeNameFilter);

        // Deserialize using the options built above
        TestBean bean = (TestBean) JsonReader.read(json, builder.build());

        // The "name" field should be left at its default value (null) because the filter excluded it
        assertNull("Field 'name' should have been excluded by the filter", bean.name);

        // The "value" field should be populated normally
        assertEquals("Field 'value' should be deserialized normally", 42, bean.value);
    }
}
