package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_52_SDTest {

    // Simple POJO used to verify that the MethodFilter actually influences accessor selection.
    public static class Sample {
        private String value = "field";

        public String getValue() {
            return "method";
        }
    }

    @Test
    public void testAddMethodFilter() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a MethodFilter that excludes the getter named "getValue".
        // --------------------------------------------------------------------
        // The MethodFilter functional interface expects a Method and the
        // current WriteOptions instance.  We simply ignore the options.
        MethodFilter filter = (Method m, WriteOptions opts) -> "getValue".equals(m.getName());

        // --------------------------------------------------------------------
        // 2. Add the filter to a new WriteOptionsBuilder.
        // --------------------------------------------------------------------
        // In the version of json‑io used for the kata the builder is created
        // via a public constructor (there is no static builder() method).
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addMethodFilter("skipGetValue", filter);

        // --------------------------------------------------------------------
        // 3. Verify that the filter was stored inside the builder.
        //    The builder keeps its filters in a private Map<String,MethodFilter>.
        // --------------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> map = (Map<String, MethodFilter>) mapField.get(builder);

        assertEquals("Exactly one filter should be present", 1, map.size());
        assertTrue("Filter name should be present", map.containsKey("skipGetValue"));
        assertSame("Stored filter instance must be the same as the one added",
                filter, map.get("skipGetValue"));

        // --------------------------------------------------------------------
        // 4. Build the WriteOptions and serialize a Sample instance.
        //    Because the filter excludes the getter, the serializer must fall
        //    back to field access, resulting in the JSON containing the field
        //    value ("field") rather than the method value ("method").
        // --------------------------------------------------------------------
        WriteOptions options = builder.build();

        String json = com.cedarsoftware.io.JsonWriter.objectToJson(new Sample(), options);

        // The JSON produced by json‑io for the Sample class is expected to be:
        // {"value":"field"}
        assertTrue("JSON should contain the field value", json.contains("\"value\":\"field\""));
        assertFalse("JSON should not contain the method value", json.contains("method"));
    }
}
