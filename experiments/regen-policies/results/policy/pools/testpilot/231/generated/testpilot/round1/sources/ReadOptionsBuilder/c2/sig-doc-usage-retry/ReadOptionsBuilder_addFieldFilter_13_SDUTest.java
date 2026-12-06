package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.JsonIo;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_13_SDUTest {

    /** Simple POJO used for the read test. */
    public static class Sample {
        public String publicField;
        public String secret;          // this field will be filtered out
    }

    @Test
    public void testAddFieldFilter() throws Exception {
        // 1️⃣  Create a filter that excludes the field named "secret"
        FieldFilter secretFilter = new FieldFilter() {
            @Override
            public boolean filter(Field field) {
                return "secret".equals(field.getName());
            }
        };

        // 2️⃣  Build the ReadOptions with the filter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.addFieldFilter(secretFilter);
        // the builder should be returned for chaining
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // 3️⃣  Verify that the filter is actually stored inside the builder
        // (the internal list is private – we reach it via reflection)
        Field listField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                List<?> list = (List<?>) f.get(builder);
                if (list != null && list.contains(secretFilter)) {
                    listField = f;
                    break;
                }
            }
        }
        assertNotNull("The internal field‑filter list should contain the added filter", listField);

        // 4️⃣  Use the built options to read JSON; the \"secret\" field must be ignored
        ReadOptions options = builder.build();
        String json = "{\"publicField\":\"visible\",\"secret\":\"shouldBeIgnored\"}";
        Sample result = JsonIo.read(json, Sample.class, options);

        assertEquals("visible", result.publicField);
        assertNull("The 'secret' field should be filtered out and remain null", result.secret);
    }
}
